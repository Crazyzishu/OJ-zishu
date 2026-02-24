package org.zishu.common.core.domain;

import lombok.Getter;
import lombok.Setter;


/**
 * 分页查询参数传输对象（DTO）
 * 用于封装分页查询所需的页码和每页数据量信息
 */
@Getter
@Setter
public class PageQueryDTO {

    private Integer pageSize = 10;  //每页的数据  必传

    private Integer pageNum = 1;   //第几页   必传
}
