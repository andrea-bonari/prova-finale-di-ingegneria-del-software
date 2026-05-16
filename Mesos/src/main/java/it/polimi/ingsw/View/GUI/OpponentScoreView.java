package it.polimi.ingsw.View.GUI;

import java.util.List;
public class OpponentScoreView extends ScoreView {
    private final List<PlayerInfo> opponents;
    private int currentIndex=0;
    public OpponentScoreView(List<PlayerInfo> opponents){
        super(opponents.get(0).name(),opponents.get(0).avatarPath());
        this.opponents=opponents;
    }
    public void nextOppo(){
        currentIndex=(currentIndex+1)%opponents.size();
        PlayerInfo p=opponents.get(currentIndex);
        setPlayerName(p.name());
        setAvatarImage(p.avatarPath());
    }
}
