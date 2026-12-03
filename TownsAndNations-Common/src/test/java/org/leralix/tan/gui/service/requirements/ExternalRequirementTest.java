package org.leralix.tan.gui.service.requirements;

import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.leralix.tan.BasicTest;
import org.leralix.tan.api.internal.managers.RequirementManager;
import org.leralix.tan.data.territory.Territory;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.tan.api.interfaces.requirement.TanRequirement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExternalRequirementTest extends BasicTest {

    private Plugin enabledPlugin() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.isEnabled()).thenReturn(true);
        when(plugin.getName()).thenReturn("TestPlugin");
        return plugin;
    }

    @Test
    void providerReceivesContextAndBlocksWhenNotFulfilled() {
        PlayerMock player = server.addPlayer();
        Territory town = townStorage.newTown("test");
        RequirementManager manager = new RequirementManager();

        manager.registerLevelUpRequirement(enabledPlugin(), context -> {
            assertEquals(town, context.territory());
            assertEquals(2, context.currentLevel());
            assertEquals(3, context.targetLevel());
            assertEquals(player, context.viewer());
            return List.of(
                    TanRequirement.of("Farms: 140/200", false),
                    TanRequirement.of("Houses: 6/5", true));
        });

        List<IndividualRequirement> requirements = manager.getLevelUpRequirements(town, 2, player);

        assertEquals(2, requirements.size());
        assertTrue(requirements.get(0).isInvalid());
        assertFalse(requirements.get(1).isInvalid());
    }

    @Test
    void disabledPluginsAndUnregisteredProvidersAreIgnored() {
        PlayerMock player = server.addPlayer();
        Territory town = townStorage.newTown("test");
        RequirementManager manager = new RequirementManager();

        Plugin disabled = mock(Plugin.class);
        when(disabled.isEnabled()).thenReturn(false);
        manager.registerLevelUpRequirement(disabled, context -> List.of(TanRequirement.of("x", false)));

        Plugin removed = enabledPlugin();
        manager.registerLevelUpRequirement(removed, context -> List.of(TanRequirement.of("y", false)));
        manager.unregisterAll(removed);

        assertTrue(manager.getLevelUpRequirements(town, 1, player).isEmpty());
    }

    @Test
    void failingProviderIsSkipped() {
        PlayerMock player = server.addPlayer();
        Territory town = townStorage.newTown("test");
        RequirementManager manager = new RequirementManager();

        manager.registerLevelUpRequirement(enabledPlugin(), context -> {
            throw new IllegalStateException("boom");
        });

        assertTrue(manager.getLevelUpRequirements(town, 1, player).isEmpty());
    }

    @Test
    void failingRequirementIsNotFulfilled() {
        TanRequirement broken = new TanRequirement() {
            @Override
            public String getDescription() {
                throw new IllegalStateException("boom");
            }

            @Override
            public boolean isFulfilled() {
                throw new IllegalStateException("boom");
            }
        };
        ExternalRequirement requirement = new ExternalRequirement(enabledPlugin(), broken);

        assertTrue(requirement.isInvalid());
        assertNull(requirement.getLine());
    }
}
