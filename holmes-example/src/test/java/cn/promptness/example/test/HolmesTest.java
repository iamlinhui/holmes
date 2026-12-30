package cn.promptness.example.test;


import cn.promptness.example.BookApplication;
import cn.promptness.example.service.impl.BookServiceImpl;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(classes = BookApplication.class)
public class HolmesTest {

    @Resource
    private StrategyNodeUtil strategyNodeUtil;

    @Test
    public void testHolmes() throws Exception {
        List<StrategyNode> strategyNodes = strategyNodeUtil.initStrategy(BookServiceImpl.class);
        assertFalse(strategyNodes.isEmpty());
        System.out.println(JSON.toJSONString(strategyNodes));
    }
}