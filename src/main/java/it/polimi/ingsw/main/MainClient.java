package it.polimi.ingsw.main;

import it.polimi.ingsw.client.ClientConfig;
import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.view.GUIView;
import it.polimi.ingsw.view.TUIView;
import it.polimi.ingsw.view.ViewInterface;

import java.io.IOException;
import java.util.Scanner;

/**
 * The main entry point for the Client application.<p>
 * This class handles the initialization of the client configuration. It supports two
 * modes of operation for parsing configuration parameters:
 * <ul>
 *     <li><b>CLI mode:</b> Parsing parameters directly from the command-line arguments.</li>
 *     <li><b>Interactive TUI mode:</b> Prompting the user for parameters via Textual User Interface menu
 *     if no command-line arguments are provided.</li>
 * </ul>
 * After a valid {@link ClientConfig} is obtained, it instantiates the appropriate view interface and starts the {@link ClientController}.
 */
public class MainClient {
    /**
     * The main method serves as the entry point for the Client application. It initializes the client configuration
     * either from command-line arguments or via an interactive TUI menu, and then starts the client controller with the selected view interface.
     *
     * @param args the command-line arguments
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the thread is interrupted
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        ClientConfig config;

        if (args.length == 0) {
            config = promptFromTui();
        } else {
            try {
                config = parseArgs(args);
            } catch (IllegalArgumentException e) {
                System.err.println("[ERROR] " + e.getMessage());
                printHelp();
                System.exit(1);
                return;
            }
        }

        System.out.println("Starting client with: " + config);

        ViewInterface view = switch (config.UI) {
            case "tui" -> new TUIView();
            case "gui" -> GUIView.getInstance();
            default -> throw new IllegalStateException("Unexpected UI type: " + config.UI);
        };

        new ClientController(config, view).run();
    }

    /**
     * Displays an interactive textual configuration menu to te user via standard input.<p>
     * This method forces the user to manually type all configuration parameters. It doesn't provide
     * fallback values and loops until a valid input is entered for each prompt.
     *
     * @return a fully populated and valid {@link ClientConfig} object
     */
    private static ClientConfig promptFromTui() {
        @SuppressWarnings("resource")
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Client Configuration Menu ===");

        String connectionType;
        while (true) {
            System.out.print("Select connection type [rmi/socket]: ");

            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("rmi") || input.equals("socket")) {
                connectionType = input;
                break;
            }

            System.out.println("[ERROR] Connection type is required. Please type 'rmi' or 'socket'.");
        }

        String host;
        while (true) {
            System.out.print("Enter server IP address: ");

            String input = scanner.nextLine().trim().toLowerCase();
            if (isValidIp(input)) {
                host = input;
                break;
            }

            System.out.println("[ERROR] Valid IP address is required. Format: 4 octets between 0 and 255 (e.g., 151.216.106.43).");
        }

        int port;
        while (true) {
            System.out.print("Enter server port (standard RMI: 1099): ");

            String input = scanner.nextLine().trim().toLowerCase();
            if (input.isEmpty()) {
                System.out.println("[ERROR] Port is required.");
                continue;
            }

            try {
                int parsedPort = Integer.parseInt(input);
                if (parsedPort >= 1024 && parsedPort <= 65535) {
                    port = parsedPort;
                    break;
                }
                System.out.println("[ERROR] Port must be between 1024 and 65535.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid port value. Must be an integer.");
            }
        }

        String UI;
        while (true) {
            System.out.print("Select User Interface [tui/gui]: ");

            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("tui") || input.equals("gui")) {
                UI = input;
                break;
            }

            System.out.println("[ERROR] UI type is required. Please type 'tui' or 'gui'.");
        }

        return new ClientConfig(connectionType, host, port, UI);
    }

    /**
     * Parses the command-line arguments to build the client configuration.
     *
     * @param args an array of string arguments passed from the command line
     * @return a {@link ClientConfig} contain the configuration mapped from the flags
     * @throws IllegalArgumentException if an invalid flag, ill-formatted IP,
     *                                  out-of-bounds port or missing values are provided
     */
    private static ClientConfig parseArgs(String[] args) {
        String connectionType = "";
        String host = "";
        int port = 0;
        String UI = "";

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--connection": {
                    requireNextArg(args, i, "--connection");
                    String connVal = args[++i].toLowerCase();
                    connectionType = switch (connVal) {
                        case "socket" -> "socket";
                        case "rmi" -> "rmi";
                        default -> throw new IllegalArgumentException("Invalid connection type: " + connVal);
                    };
                    break;
                }
                case "--host": {
                    requireNextArg(args, i, "--host");
                    host = args[++i];
                    if (!isValidIp(host))
                        throw new IllegalArgumentException("Invalid IP address format: " + host);
                    break;
                }
                case "--port": {
                    requireNextArg(args, i, "--port");

                    try {
                        port = Integer.parseInt(args[++i]);
                        if (port < 1024 || port > 65535)
                            throw new IllegalArgumentException("Port must be between 1024 and 65535.");
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid port value. Must be an integer.");
                    }
                    break;
                }
                case "--gui": {
                    UI = "gui";
                    break;
                }
                case "--tui": {
                    UI = "tui";
                    break;
                }
                case "-h":
                case "--help": {
                    printHelp();
                    System.exit(0);
                }
                default:
                    throw new IllegalArgumentException("Unknown argument: " + args[i]);
            }
        }

        return new ClientConfig(connectionType, host, port != 0 ? port : (connectionType.equals("rmi") ? 1099 : 56789), UI);
    }

    /**
     * Helper method to ensure that flag which requires an additional value
     * is actually followed by another argument in the array.
     *
     * @param args  the full array of command-line arguments
     * @param index the current index representing the checked flag
     * @param flag  the name of the flag being checked (used for the error message)
     * @throws IllegalArgumentException if the flag is the last element in the array
     */
    private static void requireNextArg(String[] args, int index, String flag) {
        if (index + 1 >= args.length)
            throw new IllegalArgumentException("Flag\"" + flag + "\" requires a value.");
    }

    /**
     * Prints the usage help message to the standard output stream, describing
     * all available CLI options, and usage example.
     */
    private static void printHelp() {
        System.out.println("""
                Usage options:
                	--connection <socket|rmi>
                	--host <ip>
                	--port <port>
                	--tui
                	--gui
                	--help, -h
                
                Example:
                	java ClientMain --connection rmi --host 151.216.106.43 --port 1099 --gui
                """);
    }

    /**
     * Validates whether a given string is a valid IPv4 address format.<p>
     * It verifies that the string contains exactly 4 dot-separated octets,
     * each ranging 0 to 255, without allowing zeros or non-numeric characters.
     *
     * @param ip the string representation of the IP address to validate
     * @return {@code true} if the string matches a valid IPv4 format, {@code false} otherwise
     */
    private static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty()) return false;

        String[] parts = ip.split("\\.", -1);
        if (parts.length != 4) return false;

        try {
            for (String part : parts) {
                if (part.isEmpty()) return false;

                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) return false;

                if (part.length() > 1 && part.startsWith("0")) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}