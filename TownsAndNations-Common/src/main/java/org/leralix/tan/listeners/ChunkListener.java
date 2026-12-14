package org.leralix.tan.listeners;

import com.destroystokyo.paper.MaterialTags;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.BlastFurnace;
import org.bukkit.block.Block;
import org.bukkit.block.Smoker;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.ItemStack;
import org.leralix.tan.data.chunk.IClaimedChunk;
import org.leralix.tan.data.chunk.TerritoryChunk;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.permission.ChunkPermissionType;
import org.leralix.tan.data.territory.relation.TownRelation;
import org.leralix.tan.storage.SudoPlayerStorage;
import org.leralix.tan.storage.stored.ClaimStorage;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.constants.Constants;

import java.util.EnumSet;
import java.util.Set;

public class ChunkListener implements Listener {

    private static final String PROPERTY_SIGN_METADATA = "propertySign";
    private static final String FORT_FLAG_METADATA = "fortFlag";

    private final PlayerDataStorage playerDataStorage;

    private final ClaimStorage claimStorage;

    private final Set<Material> furnaceList = Set.of(Material.FURNACE, Material.BLAST_FURNACE, Material.SMOKER);

    private final Set<Material> minecartList = Set.of(Material.MINECART, Material.CHEST_MINECART, Material.FURNACE_MINECART, Material.TNT_MINECART, Material.HOPPER_MINECART);

    private final SudoPlayerStorage sudoPlayerStorage;

    public ChunkListener(PlayerDataStorage playerDataStorage, ClaimStorage claimStorage, SudoPlayerStorage sudoPlayerStorage) {
        this.sudoPlayerStorage = sudoPlayerStorage;
        this.playerDataStorage = playerDataStorage;
        this.claimStorage = claimStorage;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Block breakedBlock = event.getBlock();
        Location loc = breakedBlock.getLocation();

        //Check if the block is a property sign
        if (breakedBlock.hasMetadata(PROPERTY_SIGN_METADATA)) {
            event.setCancelled(true);
            return;
        }

        //Check if the block is a fort banner
        if (breakedBlock.hasMetadata(FORT_FLAG_METADATA)) {
            event.setCancelled(true);
            return;
        }

        if (isContainer(breakedBlock.getType()) && Constants.getDoublePermissionCheck().isBreackChestNeedinteractChestPermission()
                && !canPlayerDoAction(loc, player, EnumSet.of(ChunkPermissionType.BREAK_BLOCK, ChunkPermissionType.INTERACT_CHEST))
        ) {
            event.setCancelled(true);
        }

        if (furnaceList.contains(breakedBlock.getType()) && Constants.getDoublePermissionCheck().isBreackChestNeedinteractChestPermission() &&
                !canPlayerDoAction(loc, player, EnumSet.of(ChunkPermissionType.BREAK_BLOCK, ChunkPermissionType.INTERACT_FURNACE))
        ) {
            event.setCancelled(true);
        }

        if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBucketFillEvent(PlayerBucketFillEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Location loc = event.getBlock().getLocation();

        if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onBucketEmptyEvent(PlayerBucketEmptyEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Location loc = event.getBlock().getLocation();

        if (!canPlayerDoAction(loc, player, ChunkPermissionType.PLACE_BLOCK)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onPlayerInteractEvent(PlayerInteractEvent event) {
        if(event.getHand() == null){
            return;
        }

        if (Constants.noCheckIfEventCancelled() && event.useItemInHand() == Event.Result.DENY) {
            return;
        }

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();

        ItemStack itemInHand = event.getItem();
        if(itemInHand != null &&
                (MaterialTags.SPAWN_EGGS.isTagged(itemInHand.getType()) ||
                itemInHand.getType() == Material.EGG ||
                itemInHand.getType() == Material.BROWN_EGG||
                itemInHand.getType() == Material.BLUE_EGG) && !canPlayerDoAction(player.getLocation(), player, ChunkPermissionType.USE_EGGS)
        ){
            event.setCancelled(true);
            return;
        }

        if (block == null)
            return;

        BlockData blockData = block.getBlockData();
        Material materialType = block.getType();
        Material materialBlock = blockData.getMaterial();

        Location loc = block.getLocation();

        //Check if the block is a property sign
        if (block.hasMetadata(PROPERTY_SIGN_METADATA)) {
            event.setCancelled(true);
            return;
        }

        //Check if the block is a fort sign

        if (Tag.BUTTONS.isTagged(materialType) ||
                materialBlock == Material.LEVER) {

            if (!canPlayerDoAction(loc, event.getPlayer(), ChunkPermissionType.INTERACT_BUTTON)) {
                event.setCancelled(true);
            }
        } else if (isContainer(materialBlock)) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_CHEST)) {
                event.setCancelled(true);
            }
        } else if (
                Tag.DOORS.isTagged(materialType) ||
                        Tag.TRAPDOORS.isTagged(materialType) ||
                        Tag.FENCE_GATES.isTagged(materialType)) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_DOOR)) {
                event.setCancelled(true);
            }
        } else if (
                Tag.CANDLES.isTagged(materialType) ||
                        Tag.CANDLE_CAKES.isTagged(materialType) ||
                        Tag.FLOWER_POTS.isTagged(materialType) ||
                        Tag.CAULDRONS.isTagged(materialType) ||
                        materialBlock == Material.COMPOSTER ||
                        Tag.ALL_SIGNS.isTagged(materialType) ||
                        materialBlock == Material.CHISELED_BOOKSHELF ||
                        Tag.CAMPFIRES.isTagged(materialType) ||
                        materialBlock == Material.BEACON

        ) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_DECORATIVE_BLOCK)) {
                event.setCancelled(true);
            }
        } else if (
                materialBlock == Material.JUKEBOX ||
                        materialBlock == Material.NOTE_BLOCK
        ) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_MUSIC_BLOCK)) {
                event.setCancelled(true);
            }
        } else if (
                materialBlock == Material.REDSTONE_WIRE ||
                        materialBlock == Material.REPEATER ||
                        materialBlock == Material.COMPARATOR ||
                        materialBlock == Material.DAYLIGHT_DETECTOR) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_REDSTONE)) {
                event.setCancelled(true);
            }
        } else if (itemInHand != null && itemInHand.getType() == Material.BONE_MEAL) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_BONE_MEAL)) {
                event.setCancelled(true);
            }
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null && event.getClickedBlock().getType() == Material.SWEET_BERRY_BUSH) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_BERRIES))
                event.setCancelled(true);
        } else if ((event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && Tag.ITEMS_BOATS.isTagged(player.getInventory().getItem(event.getHand()).getType())) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_BOAT))
                event.setCancelled(true);
        } else if ((event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && minecartList.contains(player.getInventory().getItem(event.getHand()).getType())) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_MINECART))
                event.setCancelled(true);
        } else if (event.getAction() == Action.PHYSICAL &&
                event.getClickedBlock().getType() == Material.FARMLAND &&
                !canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
            event.setCancelled(true);
        }
    }

    private static boolean isContainer(Material materialBlock) {
        return materialBlock == Material.CHEST ||
                materialBlock == Material.COPPER_CHEST ||
                materialBlock == Material.EXPOSED_COPPER_CHEST ||
                materialBlock == Material.OXIDIZED_COPPER_CHEST ||
                materialBlock == Material.WEATHERED_COPPER_CHEST ||
                materialBlock == Material.WAXED_COPPER_CHEST ||
                materialBlock == Material.WAXED_EXPOSED_COPPER_CHEST ||
                materialBlock == Material.WAXED_OXIDIZED_COPPER_CHEST ||
                materialBlock == Material.WAXED_WEATHERED_COPPER_CHEST ||
                materialBlock == Material.TRAPPED_CHEST ||
                materialBlock == Material.BARREL ||
                materialBlock == Material.HOPPER ||
                materialBlock == Material.DISPENSER ||
                materialBlock == Material.DROPPER ||
                materialBlock == Material.BREWING_STAND ||
                materialBlock == Material.SHULKER_BOX ||
                materialBlock == Material.WHITE_SHULKER_BOX ||
                materialBlock == Material.ORANGE_SHULKER_BOX ||
                materialBlock == Material.MAGENTA_SHULKER_BOX ||
                materialBlock == Material.LIGHT_BLUE_SHULKER_BOX ||
                materialBlock == Material.YELLOW_SHULKER_BOX ||
                materialBlock == Material.LIME_SHULKER_BOX ||
                materialBlock == Material.PINK_SHULKER_BOX ||
                materialBlock == Material.GRAY_SHULKER_BOX ||
                materialBlock == Material.LIGHT_GRAY_SHULKER_BOX ||
                materialBlock == Material.CYAN_SHULKER_BOX ||
                materialBlock == Material.PURPLE_SHULKER_BOX ||
                materialBlock == Material.BLUE_SHULKER_BOX ||
                materialBlock == Material.BROWN_SHULKER_BOX ||
                materialBlock == Material.GREEN_SHULKER_BOX ||
                materialBlock == Material.RED_SHULKER_BOX ||
                materialBlock == Material.BLACK_SHULKER_BOX ||
                materialBlock == Material.CRAFTER;
    }

    @EventHandler
    public void onBlockPlaced(BlockPlaceEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Location loc = event.getBlock().getLocation();


        if (!canPlayerDoAction(loc, player, ChunkPermissionType.PLACE_BLOCK)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        if (event.getDamager() instanceof Player player) {
            Entity entity = event.getEntity();
            Location loc = entity.getLocation();


            if (isPassiveMob(entity)
            ) {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.ATTACK_PASSIVE_MOB)) {
                    event.setCancelled(true);
                }
            } else if (entity instanceof ItemFrame) {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_ITEM_FRAME)) {
                    event.setCancelled(true);
                }
            } else if (entity instanceof EnderCrystal) {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
                    event.setCancelled(true);
                }
            } else if (entity instanceof Player player2 && !canPvpHappen(player, player2)) {
                event.setCancelled(true);
            }
        }

        if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
                Entity entity = event.getEntity();
                Location loc = entity.getLocation();

                if (isPassiveMob(entity)) {
                    if (!canPlayerDoAction(loc, player, ChunkPermissionType.ATTACK_PASSIVE_MOB)) {
                        event.setCancelled(true);
                    }
                } else if (entity instanceof ItemFrame) {
                    if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_ITEM_FRAME)) {
                        event.setCancelled(true);
                    }
                } else if (entity instanceof EnderCrystal) {
                    if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
                        event.setCancelled(true);
                    }
                } else if (entity instanceof Player player2 && !canPvpHappen(player, player2)) {
                    event.setCancelled(true);
                }
            }
    }

    /**
     * Pulling a player with a fishing rod hurts and moves them, but it is not an EntityDamageByEntityEvent.
     * It follows the same PvP rules as a direct hit.
     */
    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }
        if (event.getState() != PlayerFishEvent.State.CAUGHT_ENTITY) {
            return;
        }
        if (event.getCaught() instanceof Player caught && !canPvpHappen(event.getPlayer(), caught)) {
            event.setCancelled(true);
        }
    }

    private static boolean isPassiveMob(Entity entity) {
        return entity instanceof Allay ||
                entity instanceof Axolotl ||
                entity instanceof Bat ||
                entity instanceof Camel ||
                entity instanceof Cat ||
                entity instanceof Chicken ||
                entity instanceof Cow ||
                entity instanceof Donkey ||
                entity instanceof Fox ||
                entity instanceof Frog ||
                entity instanceof HappyGhast ||
                entity instanceof Horse ||
                entity instanceof Mule ||
                entity instanceof Nautilus ||
                entity instanceof Ocelot ||
                entity instanceof Parrot ||
                entity instanceof Pig ||
                entity instanceof Rabbit ||
                entity instanceof Sheep ||
                entity instanceof SkeletonHorse ||
                entity instanceof Sniffer ||
                entity instanceof Snowman ||
                entity instanceof Squid ||
                entity instanceof Strider ||
                entity instanceof Turtle ||
                entity instanceof Villager ||
                entity instanceof WanderingTrader ||
                entity instanceof Fish ||
                entity instanceof Bee ||
                entity instanceof Dolphin ||
                entity instanceof Goat ||
                entity instanceof IronGolem ||
                entity instanceof Llama ||
                entity instanceof Panda ||
                entity instanceof PolarBear ||
                entity instanceof Wolf ||
                entity instanceof ArmorStand ||
                entity instanceof LeashHitch ||
                entity instanceof CopperGolem;
    }

    private boolean canPvpHappen(Player aggressor, Player receiver) {

        if (sudoPlayerStorage.isSudoPlayer(aggressor)) {
            return true;
        }

        if (!claimStorage.get(receiver.getLocation().getChunk()).canPvpHappen()) {
            return false;
        }

        ITanPlayer tanPlayer = playerDataStorage.get(aggressor);
        ITanPlayer tanPlayer2 = playerDataStorage.get(receiver);
        TownRelation relation = tanPlayer.getRelationWithPlayer(tanPlayer2);

        return Constants.getRelationConstants(relation).canPvP();
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        if (event.getPlayer() instanceof Player player &&
                (event.getInventory() instanceof FurnaceInventory ||
                        event.getInventory() instanceof BlastFurnace ||
                        event.getInventory() instanceof Smoker)) {

            Location loc = event.getInventory().getLocation();
            if (loc == null)
                return;
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_FURNACE)) {
                event.setCancelled(true);
            }
        }

    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();

        if (event.getRightClicked() instanceof ItemFrame itemFrame) {
            Location loc = itemFrame.getLocation();

            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_ITEM_FRAME)) {
                event.setCancelled(true);
            }
        } else if (event.getRightClicked() instanceof LeashHitch leashHitch) {
            Location loc = leashHitch.getLocation();


            if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
                event.setCancelled(true);
            }

        } else if (event.getRightClicked() instanceof LivingEntity livingEntity) {
            if (livingEntity.isLeashed()) {
                Location loc = livingEntity.getLocation();

                if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
                    event.setCancelled(true);
                }
            }
        } else if (event.getRightClicked() instanceof Boat boat) {
            Location loc = boat.getLocation();

            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_BOAT)) {
                event.setCancelled(true);
            }
        } else if (event.getRightClicked() instanceof Minecart minecart) {
            Location loc = minecart.getLocation();

            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_MINECART)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onVehicleBreak(VehicleDestroyEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        if (event.getAttacker() instanceof Player player) {
            Entity vehicle = event.getVehicle();
            Location loc = vehicle.getLocation();

            if (vehicle instanceof Boat) {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_BOAT)) {
                    event.setCancelled(true);
                }
            } else if (vehicle instanceof Minecart && !canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_MINECART)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        if (event.getRightClicked() instanceof ArmorStand armorStand) {
            Player player = event.getPlayer();
            Location loc = armorStand.getLocation();

            if (!canPlayerDoAction(loc, player, ChunkPermissionType.INTERACT_ARMOR_STAND)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerLeashEntityEvent(PlayerLeashEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Entity entity = event.getEntity();
        Location loc = entity.getLocation();

        if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
            event.setCancelled(true);
        }


    }

    @EventHandler
    public void onHangingBreakByEntityEvent(HangingBreakByEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Entity remover = event.getRemover();
        if (remover instanceof Player player) {
            Entity entity = event.getEntity();
            Location loc = entity.getLocation();

            if (entity instanceof LeashHitch) {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
                    event.setCancelled(true);
                }
            } else {
                if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
                    event.setCancelled(true);
                }
            }
        } else if (remover instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player player) {
                Entity entity = event.getEntity();
                Location loc = entity.getLocation();

                if (entity instanceof LeashHitch) {
                    if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
                        event.setCancelled(true);
                    }
                } else {
                    if (!canPlayerDoAction(loc, player, ChunkPermissionType.BREAK_BLOCK)) {
                        event.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onHangingPlaceEvent(HangingPlaceEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Block block = event.getBlock();
        Location loc = block.getLocation();

        Entity entity = event.getEntity();
        if (entity instanceof LeashHitch) {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_LEAD)) {
                event.setCancelled(true);
            }
        } else {
            if (!canPlayerDoAction(loc, player, ChunkPermissionType.PLACE_BLOCK)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerShearEntityEvent(PlayerShearEntityEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        Location loc = event.getEntity().getLocation();

        if (!canPlayerDoAction(loc, player, ChunkPermissionType.USE_SHEARS)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onExplosion(EntityExplodeEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        event.blockList().removeIf(block -> !claimStorage.get(block.getChunk()).canBeGriefByExplosion());
    }

    @EventHandler
    public void onBurning(BlockBurnEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        Chunk chunk = event.getBlock().getChunk();

        if (!claimStorage.get(chunk).canBeGriefByFire()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onFireSpreading(BlockSpreadEvent event) {

        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        if (event.getSource().getType() == Material.FIRE) {
            Chunk chunk = event.getBlock().getChunk();
            if (!claimStorage.get(chunk).canBeGriefByFire()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (Constants.noCheckIfEventCancelled() && event.isCancelled()) {
            return;
        }

        // Ignore gravity physics only
        if (event.getEntity() instanceof FallingBlock) {
            return;
        }

        Chunk chunk = event.getBlock().getChunk();

        switch (event.getEntity().getType()) {
            case PLAYER -> {
                Player player = (Player) event.getEntity();
                if (!canPlayerDoAction(event.getBlock().getLocation(), player, ChunkPermissionType.BREAK_BLOCK)) {
                    event.setCancelled(true);
                }
            }
            case VILLAGER -> {
                if (!claimStorage
                        .get(chunk)
                        .canVillagerGrief()) {
                    event.setCancelled(true);
                }
            }
            case SHEEP, RABBIT -> {
                if (!claimStorage
                        .get(chunk)
                        .canPassiveGrief()) {
                    event.setCancelled(true);
                }
            }
            case DRAGON_FIREBALL, FIREBALL, WITHER, ENDERMAN, RAVAGER, SILVERFISH -> {
                if (!claimStorage
                        .get(chunk)
                        .canHostileGrief()) {
                    event.setCancelled(true);
                }
            }

        }
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block movedBlock : event.getBlocks()) {

            Location from = movedBlock.getLocation();
            Location to = movedBlock.getRelative(event.getDirection()).getLocation();

            IClaimedChunk claimedChunkFrom = claimStorage.get(from.getChunk());
            IClaimedChunk claimedChunkTo = claimStorage.get(to.getChunk());

            if(claimedChunkFrom != claimedChunkTo && !isPistonEventAuthorizedInChunk(claimedChunkFrom, claimedChunkTo)){
                event.setCancelled(true);
                return;
            }

            Block aboveBlock = from.getWorld().getBlockAt(from.getBlockX(), from.getBlockY() + 1, from.getBlockZ());
            if(aboveBlock.hasMetadata(FORT_FLAG_METADATA)){
                event.setCancelled(true);
            }
        }
    }

    private boolean isPistonEventAuthorizedInChunk(IClaimedChunk claimedChunkFrom, IClaimedChunk claimedChunkTo) {
        if(!(claimedChunkTo instanceof TerritoryChunk territoryChunkTo)){
            return true;
        }

        if(territoryChunkTo.canPistonEnter()){
            return true;
        }

        if(claimedChunkFrom instanceof TerritoryChunk territoryChunkFrom){
            Territory territoryFrom = territoryChunkFrom.getOccupierInternal();
            Territory territoryTo = territoryChunkTo.getOccupierInternal();
            return territoryFrom == territoryTo;
        }
        return false;
    }

    private boolean canPlayerDoAction(Location location, Player player, ChunkPermissionType permissionType) {
        return canPlayerDoAction(location, player, EnumSet.of(permissionType));
    }


    private boolean canPlayerDoAction(Location location, Player player, Set<ChunkPermissionType> permissions) {

        //Player in admin mode
        if (sudoPlayerStorage.isSudoPlayer(player))
            return true;

        IClaimedChunk claimedChunk = claimStorage.get(location.getChunk());
        ITanPlayer tanPlayer = playerDataStorage.get(player);

        // Check all involved permissions, if one of them is not allowed, the action is not allowed
        for (var permission : permissions) {
            if (!claimedChunk.canPlayerDo(player, tanPlayer, permission, location)) {
                return false;
            }
        }
        return true;
    }
}
