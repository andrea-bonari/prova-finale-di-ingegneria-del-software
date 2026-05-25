cd Mesos
./mvnw compile exec:java -Dexec.mainClass="it.polimi.ingsw.Main.MainClient" -Dexec.args="$*"
