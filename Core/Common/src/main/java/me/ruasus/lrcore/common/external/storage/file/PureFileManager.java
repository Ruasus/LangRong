package me.ruasus.lrcore.common.external.storage.file;

import java.util.Map;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureFileManager extends MapManager<String, Map<String, Object>> {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Returns the file extension handled by this manager.
   *
   * @return the file extension
   */
  protected abstract String getExtension();

  /**
   * Provides additional bundled resources to load for this manager.
   *
   * @return resource names, or {@code null} if none are provided
   */
  protected String[] provideDefaultResources() {
    return null;
  }
}

// Nếu path là file, load file, nếu là dir, duyệt vào trong (có đệ quy)
// Nếu file hỏng, backup, template mới
// Nếu type sai, invalid để runtime nơi dùng nó raise lỗi (hoặc severe rồi dùng default), bắt user tự vào yml|json sửa (vì hầu hết case là do nó nghịch ngu)
// Nếu thừa key, warn (không tự xóa)
// Nếu thiếu key, dump lại vào đúng vị trí theo template (ví dụ key a b c mà bất key b thì dump vào a b c chứ không phải a c b, nếu giữ được comment nhưu dump thì càng tốt)