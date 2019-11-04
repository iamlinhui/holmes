package com.dshamc.holmes.provider;

import com.dshamc.cia.clearing.domain.CapitalExpectRepay;
import com.dshamc.cia.clearing.domain.CapitalRealRepay;
import com.dshamc.cia.clearing.domain.ExpectCalcDetail;
import com.dshamc.cia.clearing.domain.RealCalcDetail;
import com.dshamc.holmes.HolmesClearingService;
import org.apache.dubbo.config.annotation.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * @author lynn
 * @date 2019/11/4 16:58
 * @since v1.0.0
 */
@Service(version = "1.0.0")
public class HolmesClearingServiceImpl implements HolmesClearingService {

    private static final Logger logger = LoggerFactory.getLogger(HolmesClearingServiceImpl.class);


    @Holmes(strategy = "")
    @Override
    public List<CapitalExpectRepay> inExpectCalc(ExpectCalcDetail expectCalcDetail, Integer type) {
        return null;
    }

    @Override
    public Object outExpectCalc(List<CapitalExpectRepay> capitalExpectRepayList) {
        return null;
    }

    @Override
    public Object inRealCalc(RealCalcDetail realCalcDetail) {
        return null;
    }

    @Override
    public Object outRealCalc(List<CapitalRealRepay> capitalRealRepayList) {
        return null;
    }


    /**
     * 查找包下的所有类的名字
     *
     * @param packageName
     * @param showChildPackageFlag 是否需要显示子包内容
     * @return List集合，内容为类的全名
     */

    public static List<String> getClazzName(String packageName, boolean showChildPackageFlag) {

        List<String> result = new ArrayList<>();

        String suffixPath = packageName.replaceAll("\\.", "/");

        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        try {

            Enumeration<URL> urls = loader.getResources(suffixPath);

            while (urls.hasMoreElements()) {

                URL url = urls.nextElement();

                if (url != null) {

                    String protocol = url.getProtocol();

                    if ("file".equals(protocol)) {

                        String path = url.getPath();

                        System.out.println(path);

                        result.addAll(getAllClassNameByFile(new File(path), showChildPackageFlag));

                    } else if ("jar".equals(protocol)) {

                        JarFile jarFile = null;

                        try {

                            jarFile = ((JarURLConnection) url.openConnection()).getJarFile();

                        } catch (Exception e) {

                            e.printStackTrace();

                        }

                        if (jarFile != null) {

                            result.addAll(getAllClassNameByJar(jarFile, packageName, showChildPackageFlag));

                        }

                    }

                }

            }

        } catch (IOException e) {

            e.printStackTrace();

        }

        return result;

    }

    /**
     * 递归获取所有class文件的名字
     *
     * @param file
     * @param flag 是否需要迭代遍历
     * @return List
     */

    private static List<String> getAllClassNameByFile(File file, boolean flag) {

        List<String> result = new ArrayList<>();

        if (!file.exists()) {

            return result;

        }

        if (file.isFile()) {

            String path = file.getPath();

            // 注意：这里替换文件分割符要用replace。因为replaceAll里面的参数是正则表达式,而windows环境中File.separator="\\"的,因此会有问题

            if (path.endsWith(CLASS_SUFFIX)) {

                path = path.replace(CLASS_SUFFIX, "");

                // 从"/classes/"后面开始截取

                String clazzName = path.substring(path.indexOf(CLASS_FILE_PREFIX) + CLASS_FILE_PREFIX.length())

                        .replace(File.separator, PACKAGE_SEPARATOR);

                if (!clazzName.contains("$")) {

                    result.add(clazzName);

                }

            }

            return result;


        } else {

            File[] listFiles = file.listFiles();

            if (listFiles != null && listFiles.length > 0) {

                for (File f : listFiles) {

                    if (flag) {

                        result.addAll(getAllClassNameByFile(f, flag));

                    } else {

                        if (f.isFile()) {

                            String path = f.getPath();

                            if (path.endsWith(CLASS_SUFFIX)) {

                                path = path.replace(CLASS_SUFFIX, "");

                                // 从"/classes/"后面开始截取

                                String clazzName = path.substring(path.indexOf(CLASS_FILE_PREFIX) + CLASS_FILE_PREFIX.length())

                                        .replace(File.separator, PACKAGE_SEPARATOR);

                                if (!clazzName.contains("$")) {

                                    result.add(clazzName);

                                }

                            }

                        }

                    }

                }

            }

            return result;

        }

    }


    /**
     * 递归获取jar所有class文件的名字
     *
     * @param jarFile
     * @param packageName 包名
     * @param flag        是否需要迭代遍历
     * @return List
     */

    private static List<String> getAllClassNameByJar(JarFile jarFile, String packageName, boolean flag) {

        List<String> result = new ArrayList<>();

        Enumeration<JarEntry> entries = jarFile.entries();

        while (entries.hasMoreElements()) {

            JarEntry jarEntry = entries.nextElement();

            String name = jarEntry.getName();

            // 判断是不是class文件

            if (name.endsWith(CLASS_SUFFIX)) {

                name = name.replace(CLASS_SUFFIX, "").replace("/", ".");

                if (flag) {

                    // 如果要子包的文件,那么就只要开头相同且不是内部类就ok

                    if (name.startsWith(packageName) && !name.contains("$")) {

                        result.add(name);

                    }

                } else {

                    // 如果不要子包的文件,那么就必须保证最后一个"."之前的字符串和包名一样且不是内部类
                    if (packageName.equals(name.substring(0, name.lastIndexOf("."))) && !name.contains("$")) {

                        result.add(name);

                    }

                }

            }

        }

        return result;

    }


    private static final String CLASS_SUFFIX = ".class";
    private static final String CLASS_FILE_PREFIX = File.separator + "classes" + File.separator;
    private static final String PACKAGE_SEPARATOR = ".";


    public static void main(String[] args) throws ClassNotFoundException {
        //com.dshamc.cia.clearing.domain

        Package aPackage = ExpectCalcDetail.class.getPackage();
        List<String> clazzName = getClazzName(aPackage.getName(), true);


        ClassLoader classLoader = HolmesClearingServiceImpl.class.getClassLoader();

        Method[] declaredMethods = HolmesClearingServiceImpl.class.getMethods();

        for (Method declaredMethod : declaredMethods) {


            boolean aPublic = Modifier.isPublic(declaredMethod.getModifiers());

            boolean holmes = AnnotationUtils.findAnnotation(declaredMethod, Holmes.class) != null;

            if (aPublic && holmes) {

                System.out.println(declaredMethod.getName());

                Parameter[] parameters = declaredMethod.getParameters();

                // 形参列表
                for (Parameter parameter : parameters) {
                    System.out.println(parameter.getType());

                    Class<?> aClass = classLoader.loadClass(parameter.getType().getTypeName());

                    Field[] declaredFields = aClass.getDeclaredFields();

                    for (Field declaredField : declaredFields) {



                        if (clazzName.contains(declaredField.getType().getTypeName())) {
                            System.out.println(declaredField.getName() + "2112");
                        }

                    }

                }
            }
        }


    }


    public static void main2(String[] args) throws ClassNotFoundException {

        Field[] declaredFields = ExpectCalcDetail.class.getDeclaredFields();

        Class<?> aClass = ExpectCalcDetail.class.getClassLoader().loadClass("com.dshamc.cia.clearing.domain.PayOrder");


        for (Field declaredField : declaredFields) {

            Class<?> type = declaredField.getType();

//            System.out.println(type.equals(aClass));
//            System.out.println(type.equals(int.class));
//            System.out.println(type.equals(List.class));


            if (type.equals(aClass)) {

                Field[] declaredFieldsPayOrder = aClass.getDeclaredFields();

                for (Field field : declaredFieldsPayOrder) {
                    Class<?> type2 = field.getType();

                    String name = field.getName();
                    System.out.println(name);
                    System.out.println(type2.getTypeName());

                    //静态成员变量
                    Modifier.isStatic(field.getModifiers());
                }

            }

//            String name = declaredField.getName();
//            System.out.println(name);
//
//            System.out.println(type.getTypeName());
        }


    }
}
