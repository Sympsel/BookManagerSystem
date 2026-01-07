package prev.sympsel.entity;

import prev.sympsel.json.ParseJson;

/**
 * 静态常量类 从config.json 中读取程序运行所需要的常量
 */
public class ConstValue {
    // 分别为 图书编号长度、标题最大长度、价格最大长度（含小数点后两位）
    public static final int ID_LENGTH = ParseJson.getLimitConfig().getIdLength();
    public static final int TITLE_MAX_LENGTH = ParseJson.getLimitConfig().getTitleMaxLength();
    public static final int PRICE_MAX_LENGTH = ParseJson.getLimitConfig().getPriceMaxLength();

    // 分别为 主机名、用户名、密码、端口、数据库名称、图书表名
    public static final String HOST = ParseJson.getDatabaseConfig().getHost();
    public static final String USER = ParseJson.getDatabaseConfig().getUser();
    public static final String PASSWORD = ParseJson.getDatabaseConfig().getPassword();
    public static final int PORT = ParseJson.getDatabaseConfig().getPort();
    public static final String DATABASE = ParseJson.getDatabaseConfig().getDatabase();
    public static final String BOOKS_TABLE = ParseJson.getTableConfig().getName();

    // 保存图书的目录
    public static final String SAVE_PATH = ParseJson.getPathConfig().getBooksSave();
}
