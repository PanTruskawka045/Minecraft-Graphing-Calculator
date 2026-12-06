package me.pan_truskawka045.calculator.network.packet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtocolRegistryTest {
    @Test
    void loginIdsMatchPaper12111Order() {
        assertEquals(0, ProtocolRegistry.Login.SERVERBOUND_HELLO);
        assertEquals(3, ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED);
        assertEquals(0, ProtocolRegistry.Login.CLIENTBOUND_LOGIN_DISCONNECT);
        assertEquals(2, ProtocolRegistry.Login.CLIENTBOUND_LOGIN_FINISHED);
    }

    @Test
    void configurationIdsMatchPaper12111Order() {
        assertEquals(3, ProtocolRegistry.Configuration.SERVERBOUND_FINISH_CONFIGURATION);
        assertEquals(3, ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION);
        assertEquals(7, ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA);
        assertEquals(18, ProtocolRegistry.Configuration.CLIENTBOUND_SHOW_DIALOG);
    }

    @Test
    void selectedPlayIdsMatchPaper12111Order() {
        assertEquals(1, ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY);
        assertEquals(2, ProtocolRegistry.Play.CLIENTBOUND_ANIMATE);
        assertEquals(10, ProtocolRegistry.Play.CLIENTBOUND_CHANGE_DIFFICULTY);
        assertEquals(11, ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_FINISHED);
        assertEquals(12, ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_START);
        assertEquals(16, ProtocolRegistry.Play.CLIENTBOUND_COMMANDS);
        assertEquals(18, ProtocolRegistry.Play.CLIENTBOUND_CONTAINER_SET_CONTENT);
        assertEquals(32, ProtocolRegistry.Play.CLIENTBOUND_DISCONNECT);
        assertEquals(38, ProtocolRegistry.Play.CLIENTBOUND_GAME_EVENT);
        assertEquals(42, ProtocolRegistry.Play.CLIENTBOUND_INITIALIZE_BORDER);
        assertEquals(43, ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE);
        assertEquals(44, ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT);
        assertEquals(48, ProtocolRegistry.Play.CLIENTBOUND_LOGIN);
        assertEquals(62, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_ABILITIES);
        assertEquals(67, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_REMOVE);
        assertEquals(68, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE);
        assertEquals(70, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_POSITION);
        assertEquals(75, ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES);
        assertEquals(84, ProtocolRegistry.Play.CLIENTBOUND_SERVER_DATA);
        assertEquals(92, ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_CENTER);
        assertEquals(93, ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS);
        assertEquals(94, ProtocolRegistry.Play.CLIENTBOUND_SET_CURSOR_ITEM);
        assertEquals(95, ProtocolRegistry.Play.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION);
        assertEquals(97, ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA);
        assertEquals(102, ProtocolRegistry.Play.CLIENTBOUND_SET_HEALTH);
        assertEquals(103, ProtocolRegistry.Play.CLIENTBOUND_SET_HELD_SLOT);
        assertEquals(106, ProtocolRegistry.Play.CLIENTBOUND_SET_PLAYER_INVENTORY);
        assertEquals(109, ProtocolRegistry.Play.CLIENTBOUND_SET_SIMULATION_DISTANCE);
        assertEquals(111, ProtocolRegistry.Play.CLIENTBOUND_SET_TIME);
        assertEquals(119, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertEquals(137, ProtocolRegistry.Play.CLIENTBOUND_CLEAR_DIALOG);
        assertEquals(138, ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG);
        assertEquals(6, ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND);
        assertEquals(8, ProtocolRegistry.Play.SERVERBOUND_CHAT);
        assertEquals(10, ProtocolRegistry.Play.SERVERBOUND_CHUNK_BATCH_RECEIVED);
        assertEquals(27, ProtocolRegistry.Play.SERVERBOUND_KEEP_ALIVE);
        assertEquals(43, ProtocolRegistry.Play.SERVERBOUND_PLAYER_LOADED);
        assertEquals(60, ProtocolRegistry.Play.SERVERBOUND_SWING);
        assertEquals(65, ProtocolRegistry.Play.SERVERBOUND_CUSTOM_CLICK_ACTION);
    }
}
