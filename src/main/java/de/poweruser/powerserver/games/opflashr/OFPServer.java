package de.poweruser.powerserver.games.opflashr;

import java.net.InetSocketAddress;

import de.poweruser.powerserver.games.GameBase;
import de.poweruser.powerserver.games.GameServerBase;
import de.poweruser.powerserver.main.MessageData;
import de.poweruser.powerserver.main.parser.dataverification.IntVerify;

public class OFPServer extends GameServerBase {

    public OFPServer(GameBase game, InetSocketAddress server) {
        super(game, server);
    }

    @Override
    public boolean processNewMessage(MessageData message) {
        return super.processNewMessage(message);
    }

    @Override
    public String getServerName() {
        if(this.queryInfo.containsKey(DataKeyEnum.HOSTNAME)) { return this.queryInfo.getData(DataKeyEnum.HOSTNAME); }
        return null;
    }

    @Override
    public int getPlayerCount() {
        IntVerify verifier = new IntVerify(0, 128);
        if(verifier.verify(this.queryInfo.getData(DataKeyEnum.NUMBEROFPLAYERS))) { return verifier.getVerifiedValue(); }
        return 0;
    }
}
