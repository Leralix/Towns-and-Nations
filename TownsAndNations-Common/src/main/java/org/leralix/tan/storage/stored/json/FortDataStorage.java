package org.leralix.tan.storage.stored.json;

import com.google.common.reflect.TypeToken;
import com.google.gson.GsonBuilder;
import org.leralix.lib.position.Vector3D;
import org.leralix.tan.data.building.fort.Fort;
import org.leralix.tan.data.building.fort.FortData;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.FortStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FortDataStorage extends JsonStorage<FortData> implements FortStorage {

    private int newFortID;
    public FortDataStorage() {
        super(
                "Forts.json",
                new TypeToken<HashMap<String, FortData>>() {
                }.getType(),
                new GsonBuilder()
                        .setPrettyPrinting()
                        .create()
        );
    }

    @Override
    public List<Fort> getForts() {
        return new ArrayList<>(getAll().values());
    }

    @Override
    public Fort getFort(String fortID) {
        return get(fortID);
    }

    @Override
    public Fort register(Vector3D position, Territory owningTerritory) {
        FortData fort = new FortData("F" + newFortID, position, Lang.DEFAULT_FORT_NAME.get(Integer.toString(newFortID)).translateDefault(), owningTerritory);
        put(fort.getID(), fort);
        save();
        newFortID++;
        return fort;
    }

    @Override
    public void delete(String fortID) {
        Fort fort = getFort(fortID);
        if (fort == null) {
            return;
        }
        Territory owner = fort.getOwner();
        owner.removeFort(fortID);
        super.delete(fortID);
        save();
    }
}
