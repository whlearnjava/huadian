package com.itheima.huadianchat.common.common.utils.discover;

import com.itheima.huadianchat.common.common.utils.discover.domain.UrlInfo;
import org.jsoup.nodes.Document;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * ClassName: UrlDiscover
 * Package: com.itheima.huadianchat.common.common.utils.discover.domain
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/13 9:02
 * @Version 1.0
 */
public interface UrlDiscover {
    @Nullable
    Map<String, UrlInfo> getUrlContentMap(String content);

    @Nullable
    UrlInfo getContent(String url);

    @Nullable
    String getTitle(Document document);

    @Nullable
    String getDescription(Document document);

    @Nullable
    String getImage(String url, Document document);
}
