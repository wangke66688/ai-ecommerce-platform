package org.example.dianshang.vo;


import lombok.Data;
//隐藏productCategroy中的一些信息,只返回指定信息
@Data
public class productCategroyVo {
    //返回商品分类的id
    private Long id;
    //返回商品分类的名称
    private String name;
    //返回商品分类的排序
    private Integer sort;
}
