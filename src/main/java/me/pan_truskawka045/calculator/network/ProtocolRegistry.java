package me.pan_truskawka045.calculator.network;

public final class ProtocolRegistry {
    private ProtocolRegistry() {
    }

    public static final class Handshake {
        public static final int SERVERBOUND_INTENTION = 0x00;

        private Handshake() {
        }
    }

    public static final class Status {
        public static final int CLIENTBOUND_STATUS_RESPONSE = 0x00;
        public static final int CLIENTBOUND_PONG_RESPONSE = 0x01;
        public static final int SERVERBOUND_STATUS_REQUEST = 0x00;
        public static final int SERVERBOUND_PING_REQUEST = 0x01;

        private Status() {
        }
    }

    public static final class Login {

        public static final int SERVERBOUND_HELLO = 0x00;
        public static final int SERVERBOUND_KEY = 0x01;
        public static final int SERVERBOUND_CUSTOM_QUERY_ANSWER = 0x02;
        public static final int SERVERBOUND_LOGIN_ACKNOWLEDGED = 0x03;
        public static final int SERVERBOUND_COOKIE_RESPONSE = 0x04;

        public static final int CLIENTBOUND_LOGIN_DISCONNECT = 0x00;
        public static final int CLIENTBOUND_HELLO = 0x01;
        public static final int CLIENTBOUND_LOGIN_FINISHED = 0x02;
        public static final int CLIENTBOUND_LOGIN_COMPRESSION = 0x03;
        public static final int CLIENTBOUND_CUSTOM_QUERY = 0x04;
        public static final int CLIENTBOUND_COOKIE_REQUEST = 0x05;

        private Login() {
        }
    }

    public static final class Configuration {

        public static final int SERVERBOUND_CLIENT_INFORMATION = 0x00;
        public static final int SERVERBOUND_COOKIE_RESPONSE = 0x01;
        public static final int SERVERBOUND_CUSTOM_PAYLOAD = 0x02;
        public static final int SERVERBOUND_FINISH_CONFIGURATION = 0x03;
        public static final int SERVERBOUND_KEEP_ALIVE = 0x04;
        public static final int SERVERBOUND_PONG = 0x05;
        public static final int SERVERBOUND_RESOURCE_PACK = 0x06;
        public static final int SERVERBOUND_SELECT_KNOWN_PACKS = 0x07;
        public static final int SERVERBOUND_CUSTOM_CLICK_ACTION = 0x08;
        public static final int SERVERBOUND_ACCEPT_CODE_OF_CONDUCT = 0x09;

        public static final int CLIENTBOUND_COOKIE_REQUEST = 0x00;
        public static final int CLIENTBOUND_CUSTOM_PAYLOAD = 0x01;
        public static final int CLIENTBOUND_DISCONNECT = 0x02;
        public static final int CLIENTBOUND_FINISH_CONFIGURATION = 0x03;
        public static final int CLIENTBOUND_KEEP_ALIVE = 0x04;
        public static final int CLIENTBOUND_PING = 0x05;
        public static final int CLIENTBOUND_RESET_CHAT = 0x06;
        public static final int CLIENTBOUND_REGISTRY_DATA = 0x07;
        public static final int CLIENTBOUND_RESOURCE_PACK_POP = 0x08;
        public static final int CLIENTBOUND_RESOURCE_PACK_PUSH = 0x09;
        public static final int CLIENTBOUND_STORE_COOKIE = 0x0A;
        public static final int CLIENTBOUND_TRANSFER = 0x0B;
        public static final int CLIENTBOUND_UPDATE_ENABLED_FEATURES = 0x0C;
        public static final int CLIENTBOUND_UPDATE_TAGS = 0x0D;
        public static final int CLIENTBOUND_SELECT_KNOWN_PACKS = 0x0E;
        public static final int CLIENTBOUND_CUSTOM_REPORT_DETAILS = 0x0F;
        public static final int CLIENTBOUND_SERVER_LINKS = 0x10;
        public static final int CLIENTBOUND_CLEAR_DIALOG = 0x11;
        public static final int CLIENTBOUND_SHOW_DIALOG = 0x12;
        public static final int CLIENTBOUND_CODE_OF_CONDUCT = 0x13;

        private Configuration() {
        }
    }

    public static final class Play {

        public static final int SERVERBOUND_ACCEPT_TELEPORTATION = 0x00;
        public static final int SERVERBOUND_CHAT_COMMAND = 0x06;
        public static final int SERVERBOUND_CHAT = 0x08;
        public static final int SERVERBOUND_CHUNK_BATCH_RECEIVED = 0x0A;
        public static final int SERVERBOUND_CONFIGURATION_ACKNOWLEDGED = 0x0F;
        public static final int SERVERBOUND_KEEP_ALIVE = 0x1B;
        public static final int SERVERBOUND_MOVE_PLAYER_POS = 0x1D;
        public static final int SERVERBOUND_MOVE_PLAYER_POS_ROT = 0x1E;
        public static final int SERVERBOUND_MOVE_PLAYER_ROT = 0x1F;
        public static final int SERVERBOUND_MOVE_PLAYER_STATUS_ONLY = 0x20;
        public static final int SERVERBOUND_PLAYER_LOADED = 0x2B;
        public static final int SERVERBOUND_SWING = 0x3C;
        public static final int SERVERBOUND_CUSTOM_CLICK_ACTION = 0x41;

        public static final int CLIENTBOUND_ADD_ENTITY = 0x01;
        public static final int CLIENTBOUND_ANIMATE = 0x02;
        public static final int CLIENTBOUND_CHANGE_DIFFICULTY = 0x0A;
        public static final int CLIENTBOUND_CHUNK_BATCH_FINISHED = 0x0B;
        public static final int CLIENTBOUND_CHUNK_BATCH_START = 0x0C;
        public static final int CLIENTBOUND_COMMANDS = 0x10;
        public static final int CLIENTBOUND_CONTAINER_SET_CONTENT = 0x12;
        public static final int CLIENTBOUND_DISCONNECT = 0x20;
        public static final int CLIENTBOUND_ENTITY_POSITION_SYNC = 0x23;
        public static final int CLIENTBOUND_GAME_EVENT = 0x26;
        public static final int CLIENTBOUND_INITIALIZE_BORDER = 0x2A;
        public static final int CLIENTBOUND_KEEP_ALIVE = 0x2B;
        public static final int CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT = 0x2C;
        public static final int CLIENTBOUND_LOGIN = 0x30;
        public static final int CLIENTBOUND_PLAYER_ABILITIES = 0x3E;
        public static final int CLIENTBOUND_PLAYER_INFO_REMOVE = 0x43;
        public static final int CLIENTBOUND_PLAYER_INFO_UPDATE = 0x44;
        public static final int CLIENTBOUND_PLAYER_POSITION = 0x46;
        public static final int CLIENTBOUND_REMOVE_ENTITIES = 0x4B;
        public static final int CLIENTBOUND_RESPAWN = 0x4F;
        public static final int CLIENTBOUND_ROTATE_HEAD = 0x51;
        public static final int CLIENTBOUND_SERVER_DATA = 0x54;
        public static final int CLIENTBOUND_SET_CHUNK_CACHE_CENTER = 0x5C;
        public static final int CLIENTBOUND_SET_CHUNK_CACHE_RADIUS = 0x5D;
        public static final int CLIENTBOUND_SET_CURSOR_ITEM = 0x5E;
        public static final int CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION = 0x5F;
        public static final int CLIENTBOUND_SET_ENTITY_DATA = 0x61;
        public static final int CLIENTBOUND_SET_HEALTH = 0x66;
        public static final int CLIENTBOUND_SET_HELD_SLOT = 0x67;
        public static final int CLIENTBOUND_SET_PLAYER_INVENTORY = 0x6A;
        public static final int CLIENTBOUND_SET_SIMULATION_DISTANCE = 0x6D;
        public static final int CLIENTBOUND_SET_TIME = 0x6F;
        public static final int CLIENTBOUND_SYSTEM_CHAT = 0x77;
        public static final int CLIENTBOUND_CLEAR_DIALOG = 0x89;
        public static final int CLIENTBOUND_SHOW_DIALOG = 0x8A;

        private Play() {
        }
    }
}
