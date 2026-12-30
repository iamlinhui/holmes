package cn.promptness.holmes.core.pojo;

import com.google.common.collect.Sets;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 值类型枚举
 *
 * @author lynn
 * @since v1.0.0
 */
@Getter
public enum ValueType {

    INTEGER(Integer.class, int.class),
    LONG(Long.class, long.class),
    DOUBLE(Double.class, double.class),
    STRING(String.class),
    BIG_DECIMAL(BigDecimal.class),
    DATE(Date.class),
    ARRAY(List.class, Set.class),
    BOOLEAN(Boolean.class, boolean.class),
    ENUM(),
    ROOT(),
    DOMAIN();

    private final Set<String> clazzList;

    private static final Map<String, ValueType> INDEX = new HashMap<>();

    static {
        for (ValueType valueType : values()) {
            for (String clazzName : valueType.clazzList) {
                INDEX.put(clazzName, valueType);
            }
        }
    }

    ValueType(Class<?>... clazzArr) {
        clazzList = Sets.newHashSet();
        for (Class<?> clazz : clazzArr) {
            clazzList.add(clazz.getName());
        }
    }

    /**
     * 根据Class获取对应的ValueType
     *
     * @param clazz 类型
     * @return ValueType，未匹配返回null（会被当作DOMAIN处理）
     */
    public static ValueType getInstance(Class<?> clazz) {
        if (clazz.isEnum()) {
            return ENUM;
        }
        if (clazz.isArray()) {
            return ARRAY;
        }
        ValueType valueType = INDEX.get(clazz.getName());
        if (valueType != null) {
            return valueType;
        }
        // DOMAIN的类名清单由@EnableHolmes扫描在运行期注册，晚于静态索引构建
        return DOMAIN.clazzList.contains(clazz.getName()) ? DOMAIN : null;
    }
}
