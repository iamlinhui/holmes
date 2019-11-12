package com.dshamc.holmes.core.pojo;

import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.holmes.core.utils.DomainUtil;
import com.google.common.collect.Sets;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
public enum ValueType {


    /**
     *
     */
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

    DOMAIN(DomainUtil.getClazzName(ExpectCalcDetail.class.getPackage().getName(), Boolean.TRUE));

    private Set<String> clazzList;

    ValueType(Class... clazzArr) {
        clazzList = Sets.newHashSet();
        for (Class clazz : clazzArr) {
            clazzList.add(clazz.getName());
        }

    }

    ValueType() {
        clazzList = Sets.newHashSet();
    }

    ValueType(String... clazzStr) {
        clazzList = Sets.newHashSet(clazzStr);
    }

    ValueType(List<String> clazzStrList) {
        clazzList = Sets.newHashSet(clazzStrList);
    }


    private static Set<String> allClazzNameList = Sets.newHashSet();

    static {
        for (ValueType valueType : ValueType.values()) {
            allClazzNameList.addAll(valueType.getClazzList());
        }
    }

    public static ValueType getInstance(Class clazz) {

        if (clazz.isEnum()) {
            return ENUM;
        }

        for (ValueType valueType : ValueType.values()) {
            if (valueType.getClazzList().contains(clazz.getName())) {
                return valueType;
            }
        }
        return null;
    }
}
