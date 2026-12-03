package org.leralix.tan.events.newsletter;

import org.leralix.tan.events.newsletter.news.*;
import org.tan.api.events.*;

public class NewsletterEvents implements TanListener {

    private final NewsletterStorage newsletterStorage;

    public NewsletterEvents(NewsletterStorage newsletterStorage) {
        this.newsletterStorage = newsletterStorage;
    }

    @EventHandler
    public void onDefenderAcceptDemands(AttackCancelledByDefenderEvent event) {
        newsletterStorage.register(new AttackCancelledByDefenderNewsletter(event.getDefenderTerritory(), event.getAttackerTerritory()));
    }

    @EventHandler
    public void onDiplomacyProposalAccepted(DiplomacyProposalAcceptedEvent event) {
        newsletterStorage.register(
                new DiplomacyAcceptedNews(
                        event.getProposingTerritory(),
                        event.getReceivingTerritory(),
                        event.getNewDiplomacy(),
                        event.isSuperior()
                ));
    }

    @EventHandler
    public void onDiplomacyProposal(DiplomacyProposalEvent event) {
        newsletterStorage.register(
                new DiplomacyProposalNews(
                        event.getProposingTerritory(),
                        event.getReceivingTerritory(),
                        event.getProposedDiplomacy()
                ));
    }

    @EventHandler
    public void onPlayerJoinTown(PlayerJoinTownEvent event) {
        newsletterStorage.register(new PlayerJoinTownNews(event.getPlayer(), event.getTown()));
    }

    @EventHandler
    public void onPlayerRequestJoinTown(PlayerJoinRequestEvent event){
        newsletterStorage.register(new PlayerJoinRequestNews(event.getPlayer(), event.getTown()));
    }

    @EventHandler
    public void onRegionCreated(RegionCreatedEvent event) {
        newsletterStorage.register(new RegionCreationNews(event.getRegion(), event.getExecutor()));
    }

    @EventHandler
    public void onRegionDeleted(RegionDeletedEvent event) {
        newsletterStorage.register(new RegionDeletedNews(event.getRegion(), event.getExecutor()));
    }

    @EventHandler
    public void onNationCreated(NationCreatedEvent event) {
        newsletterStorage.register(new NationCreationNews(event.getNation(), event.getExecutor()));
    }

    @EventHandler
    public void onNationDeleted(NationDeletedEvent event) {
        newsletterStorage.register(new NationDeletedNews(event.getNation(), event.getExecutor()));
    }

    @EventHandler
    public void onTerritoryIndependence(TerritoryIndependenceEvent event) {
        newsletterStorage.register(new TerritoryIndependentNews(event.getTerritory(), event.getFormerOverlord()));
    }

    @EventHandler
    public void  onTerritoryVassalAccepted(TerritoryVassalAcceptedEvent event) {
        newsletterStorage.register(new TerritoryVassalAcceptedNews(event.getNewOverlord(), event.getTerritory()));
    }

    @EventHandler
    public void onTerritoryVassalForced(TerritoryVassalForcedEvent event) {
        newsletterStorage.register(new TerritoryVassalForcedNews(event.getNewOverlord(), event.getTerritory()));
    }

    public void onTerritoryVassalProposal(TerritoryVassalProposalEvent event) {
        newsletterStorage.register(new TerritoryVassalProposalNews(event.getPotentialOverlord(), event.getTerritory()));
    }

    @EventHandler
    public void onTownCreated(TownCreatedEvent event) {
        newsletterStorage.register(new TownCreatedNews(event.getTown(), event.getExecutor()));
    }

    @EventHandler
    public void onTownDeleted(TownDeletedEvent event) {
        newsletterStorage.register(new TownDeletedNews(event.getTown(), event.getExecutor()));
    }

    @EventHandler
    public void onLandmarkClaimed(LandmarkClaimedEvent event) {
        newsletterStorage.register(new LandmarkClaimedNewsletter(event.getLandmark(), event.getNewOwner()));
    }

    @EventHandler
    public void onLandmarkUnclaimed(LandmarkUnclaimedEvent event) {
        newsletterStorage.register(new LandmarkUnclaimedNewsletter(event.getLandmark(), event.getOldOwner()));
    }

    @EventHandler
    public void onWarDeclared(WarStartEvent event) {
        newsletterStorage.register(new WarDeclaredNewsletter(event.getAttacker(), event.getDefender()));
    }
    
    @EventHandler
    public void onWarEnd(WarEndEvent event) {
        newsletterStorage.register(new WarEndedNewsletter(event.getWinner(), event.getDefeated(), event.getAppliedWargoals().size()));
    }

    @EventHandler
    public void onAttackDeclared(AttackDeclaredEvent event) {
        newsletterStorage.register(new AttackDeclaredNewsletter(event.getDefenderTerritory(), event.getAttackerTerritory()));
    }

    @EventHandler
    public void onAttackEnded(AttackEndedEvent event){
        newsletterStorage.register(new AttackEndedNewsletter(event.getAttackerTerritory(), event.getAttackerTerritory()));
    }

}