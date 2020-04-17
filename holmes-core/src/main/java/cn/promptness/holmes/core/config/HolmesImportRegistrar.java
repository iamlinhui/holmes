package cn.promptness.holmes.core.config;

import cn.promptness.holmes.core.pojo.ValueType;
import cn.promptness.holmes.core.utils.DomainUtil;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;


/**
 * HolmesImportRegistrar
 *
 * @author lynn
 * @date 2019/11/4 16:52
 * @since v1.0.0
 */
public class HolmesImportRegistrar implements ImportBeanDefinitionRegistrar {

    private static final String BASE_PACKAGES = "basePackages";
    private static final String RESOURCES = "resources";

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {

        HashSet<String> classNameSets = Sets.newHashSet();

        AnnotationAttributes annotationAttributes = AnnotationAttributes.fromMap(importingClassMetadata.getAnnotationAttributes(EnableHolmes.class.getName()));
        for (String pkg : annotationAttributes.getStringArray(BASE_PACKAGES)) {
            if (StringUtils.hasText(pkg)) {
                classNameSets.addAll(DomainUtil.getClazzName(pkg, Boolean.TRUE));
            }
        }
        ValueType.DOMAIN.getClazzList().addAll(classNameSets);
        registerBeanDefinitionIfNotExists(registry, HolmesConfiguration.class.getName(), HolmesConfiguration.class, ImmutableMap.of(RESOURCES, annotationAttributes.getStringArray(RESOURCES)));
    }

    private void registerBeanDefinitionIfNotExists(BeanDefinitionRegistry registry, String beanName, Class<?> beanClass, Map<String, Object> extraPropertyValues) {
        if (registry.containsBeanDefinition(beanName)) {
            return;
        }

        String[] candidates = registry.getBeanDefinitionNames();

        for (String candidate : candidates) {
            BeanDefinition beanDefinition = registry.getBeanDefinition(candidate);
            if (Objects.equals(beanDefinition.getBeanClassName(), beanClass.getName())) {
                return;
            }
        }

        BeanDefinition beanDefinition = BeanDefinitionBuilder.genericBeanDefinition(beanClass).getBeanDefinition();


        if (extraPropertyValues != null) {
            for (Map.Entry<String, Object> entry : extraPropertyValues.entrySet()) {
                beanDefinition.getPropertyValues().add(entry.getKey(), entry.getValue());
            }
        }

        registry.registerBeanDefinition(beanName, beanDefinition);
    }

}