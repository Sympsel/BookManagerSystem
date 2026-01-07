package prev.sympsel.json;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;

import java.io.FileReader;
import java.io.IOException;

public class ParseJson {
    private static final String CONFIG_PATH = "config.json";
    private static Config config;

    // 内部类用于映射 JSON 结构
    public static class Config {
        private Connect connect;
        private Table table;
        private Limit limit;
        private Path path;

        public Connect getConnect() {
            return connect;
        }

        public Table getTable() {
            return table;
        }

        public Limit getLimit() {
            return limit;
        }

        public Path getPath() {
            return path;
        }
    }

    public static class Connect {
        private String host;
        private String user;
        private String password;
        private int port;
        private String database;

        public String getHost() {
            return host;
        }

        public String getUser() {
            return user;
        }

        public String getPassword() {
            return password;
        }

        public int getPort() {
            return port;
        }

        public String getDatabase() {
            return database;
        }
    }

    public static class Table {
        private String name;

        public String getName() {
            return name;
        }
    }

    public static class Limit {
        private int id_length;
        private int title_max_length;
        private int price_max_length;

        public int getIdLength() {
            return id_length;
        }

        public int getTitleMaxLength() {
            return title_max_length;
        }

        public int getPriceMaxLength() {
            return price_max_length;
        }
    }

    public static class Path {
        private String books_save;

        public String getBooksSave() {
            return books_save;
        }
    }

    /**
     * 加载并解析 config.json 文件
     */
    private static void loadConfig() {
        Gson gson = new Gson();

        try (JsonReader reader = new JsonReader(new FileReader(CONFIG_PATH))) {
            config = gson.fromJson(reader, Config.class);
            System.out.println("配置文件加载成功");
        } catch (IOException e) {
            System.err.println("加载配置文件失败: " + e.getMessage());
            config = null;
        }
    }

    /**
     * 获取配置对象
     * @return 配置对象
     */
    public static Config getConfig() {
        if (config == null) {
            loadConfig();
        }
        return config;
    }

    /**
     * 获取数据库连接配置
     * @return 数据库连接配置
     */
    public static Connect getDatabaseConfig() {
        return getConfig().getConnect();
    }

    /**
     * 获取表配置
     * @return 表配置
     */
    public static Table getTableConfig() {
        return getConfig().getTable();
    }

    /**
     * 获取限制配置
     * @return 限制配置
     */
    public static Limit getLimitConfig() {
        return getConfig().getLimit();
    }

    /**
     * 获取路径配置
     * @return 路径配置
     */
    public static Path getPathConfig() {
        return getConfig().getPath();
    }
}