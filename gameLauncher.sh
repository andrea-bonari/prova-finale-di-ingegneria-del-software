#!/bin/bash

# Var Init
port=0
client_or_server=""
serverIP=""
rmi_or_socket=""
gui_or_tui=""

echo -e "Are you launching the Server or the Client for the game?\n Press [S] for server, [C] for client: "
while [[ "$client_or_server" != [sScC] ]]; do
  read -r client_or_server
done

# Server runner script
if [[ "$client_or_server" == [sS] ]]; then
  echo -e "Running Server...\n"
  cd Mesos || exit
  ./mvnw compile exec:java -Dexec.mainClass="it.polimi.ingsw.Main.MainServer"

# Client runner script
else

  # Set IP param
  echo -e "Insert Server's IP address: "
  read -r serverIP

  # Set connection mode
  while [[ "$rmi_or_socket" != [rRsS] ]]; do
    echo -e "Select connection mode [R] for RMI, [S] for Socket: "
    read -r rmi_or_socket
  done

  # Set connection parameter (Uso CONN_PARAM per consistenza con il comando finale)
  if [[ "$rmi_or_socket" == [rR] ]]; then
    CONN_PARAM="rmi"
  else
    CONN_PARAM="socket"
  fi

  # Set UI mode
  while [[ "$gui_or_tui" != [gGtT] ]]; do
    echo -e "Select UI [T] for TUI, [G] for GUI: "
    read -r gui_or_tui
  done

  # Set UI parameter (AGGIUNTI GLI SPAZI INTORNO A ==)
  if [[ "$gui_or_tui" == [gG] ]]; then
    UI_PARAM="--gui"
  else
    UI_PARAM="--tui"
  fi

  # Set Port
  while true; do
    echo -e "Select connection port (49152-65535): "
    read -r port

    if [[ "$port" =~ ^[0-9]+$ ]] && [ "$port" -ge 49152 ] && [ "$port" -le 65535 ]; then
      break
    else
      echo "Invalid port! Must be an integer between 49152 and 65535."
    fi
  done

  echo "Starting Client with configuration..."
  cd Mesos || exit

  ./mvnw compile exec:java -Dexec.mainClass="it.polimi.ingsw.Main.MainClient" -Dexec.args="--connection $CONN_PARAM --host $serverIP --port $port $UI_PARAM"
fi