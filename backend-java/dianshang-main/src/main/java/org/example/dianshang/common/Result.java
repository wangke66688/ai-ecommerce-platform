package org.example.dianshang.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
//统一返回结果封装类
public class Result {
    private Integer code;//给前端返回的状态码
    private String msg;//给前端返回的提示信息
    private Object data;//给前端返回的数据
    // 业务执行成功，带数据返回的静态方法
    public static Result success(Object data) {
        Result r = new Result();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }
    // 业务执行成功，不带数据返回的静态方法
    public static  Result success() {
        Result r = new Result();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(null);
        return r;
    }
    // 业务执行成功，返回正确的提示信息
    public static  Result success(String msg) {
        Result r = new Result();
        r.setCode(200);
        r.setMsg(msg);
        r.setData(null);
        return r;
    }
    //业务执行失败,返回错误的提示信息以及状态码
    public static Result fail(Integer code, String msg) {
        Result r = new Result();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
    //业务执行失败,返回错误的提示信息
    public static  Result fail(String msg) {
        Result r = new Result();
        r.setMsg(msg);
        return r;
    }
}
