package com.zy.aiIntelligent.temp.voc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.volcengine.service.visual.IVisualService;
import com.volcengine.service.visual.impl.VisualServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author: Larry
 * @Date: 2025 /11 /30 / 22:41
 * @Description:
 */
@Service
public class ImageTest {
    @Value("${volcengine.visual.access-key}")
    private String accessKey;

    @Value("${volcengine.visual.secret-key}")
    private String secretKey;
    public void testImg(){
        IVisualService visualService = VisualServiceImpl.getInstance();
        JSONObject req=new JSONObject();
        //请求Body(查看接口文档请求参数-请求示例，将请求参数内容复制到此)
        // 必选参数
        req.put("req_key", "high_aes_general_v30l_zt2i"); // 算法名称固定值
        req.put("prompt", "一个程序员在厕所敲代码"); // 生成图像的提示词
        req.put("seed", -1); // 默认随机种子
        req.put("width", 1024); // 自定义宽度（需和height同时传）
        req.put("height", 1024); // 自定义高度（宽高比符合1:3~3:1）
        req.put("return_url",true);
        // 3. 调用接口并处理响应
        try {
            Object response = visualService.cvProcess(req);
            // 格式化输出响应结果
            System.out.println("接口响应结果：\n" + JSON.toJSONString(response, true));
        } catch (IllegalArgumentException e) {
            // 参数错误（如宽高比不符合、prompt过长）
            System.err.println("参数校验失败：" + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            // 其他异常（网络、权限、接口内部错误）
            System.err.println("接口调用失败：");
            e.printStackTrace();
        }

    }
}
