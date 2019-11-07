package com.dshamc.holmes.provider.pojo;

import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.holmes.provider.utils.DomainUtil;
import com.google.common.collect.Lists;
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

    private List<String> clazzList;

    ValueType(Class... clazzArr) {
        clazzList = Lists.newArrayList();
        for (Class clazz : clazzArr) {
            clazzList.add(clazz.getName());
        }

    }

    ValueType() {
        clazzList = Lists.newArrayList();
    }

    ValueType(String... clazzStr) {
        clazzList = Lists.newArrayList(clazzStr);
    }

    ValueType(List<String> clazzStrList) {
        clazzList = Lists.newArrayList(clazzStrList);
    }


    private static List<String> allClazzNameList = Lists.newArrayList();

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
