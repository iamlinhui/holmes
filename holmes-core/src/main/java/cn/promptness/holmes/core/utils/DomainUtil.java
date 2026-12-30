package cn.promptness.holmes.core.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.util.ClassUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lynn
 * @date 2019/11/11 22:38
 * @since v1.0.0
 */
@Slf4j
public class DomainUtil {

    private DomainUtil() {
    }

    /**
     * 查找包下的所有类的名字
     * <p>
     * 基于 Spring 的资源扫描 + ASM 元数据读取，不加载类（不触发静态初始化），
     * 兼容文件系统目录、普通 jar、Spring Boot 嵌套 jar 以及含空格/中文的路径。
     *
     * @param packageName          包名
     * @param showChildPackageFlag 是否需要扫描子包
     * @return 类的全限定名列表（不含内部类）
     */
    public static List<String> getClazzName(String packageName, boolean showChildPackageFlag) {

        List<String> result = new ArrayList<>();

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        MetadataReaderFactory metadataReaderFactory = new CachingMetadataReaderFactory(resolver);

        String pattern = ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX + ClassUtils.convertClassNameToResourcePath(packageName) + (showChildPackageFlag ? "/**/*.class" : "/*.class");

        try {
            for (Resource resource : resolver.getResources(pattern)) {
                if (!resource.isReadable()) {
                    continue;
                }
                MetadataReader metadataReader = metadataReaderFactory.getMetadataReader(resource);
                String className = metadataReader.getClassMetadata().getClassName();
                if (!className.contains("$")) {
                    result.add(className);
                }
            }
        } catch (IOException e) {
            log.warn("Failed to scan package: {}", packageName, e);
        }
        return result;
    }

}
