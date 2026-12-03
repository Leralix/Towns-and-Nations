package org.leralix.tan.storage.invitation;

import java.util.*;

public class TownInviteDataStorage {

    private final Map<UUID, ArrayList<String>> townInviteList = new HashMap<>();

    public void addInvitation(UUID playerID, String townId){
        if(townInviteList.get(playerID) == null){
            ArrayList<String> list = new ArrayList<>();
            list.add(townId);
            townInviteList.put(playerID, list);
        }
        else{
            townInviteList.get(playerID).add(townId);
        }
    }

    public List<String> getInvitations(UUID playerUUID){
        return townInviteList.getOrDefault(playerUUID, new ArrayList<>());
    }


    public void removeInvitation(UUID playerUUID){
        townInviteList.remove(playerUUID);
    }

    public boolean isInvited(UUID playerUUID, String townID){
        if(townInviteList.get(playerUUID) == null)
            return false;
        return townInviteList.get(playerUUID).contains(townID);
    }

}
