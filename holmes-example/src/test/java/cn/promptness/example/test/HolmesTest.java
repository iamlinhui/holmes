package cn.promptness.example.test;


import cn.promptness.example.BookApplication;
import cn.promptness.example.service.impl.BookServiceImpl;
import cn.promptness.holmes.core.pojo.StrategyNode;
import cn.promptness.holmes.core.utils.StrategyNodeUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.util.List;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = BookApplication.class)
public class HolmesTest {

    @Resource
    private StrategyNodeUtil strategyNodeUtil;

    @Test
    public void testHolmes() throws Exception {
        List<StrategyNode> strategyNodes = strategyNodeUtil.initStrategy(BookServiceImpl.class);
        System.out.println(JSON.toJSONString(strategyNodes));
    }
}
