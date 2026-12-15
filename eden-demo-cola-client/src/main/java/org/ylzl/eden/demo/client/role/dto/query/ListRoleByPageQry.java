package org.ylzl.eden.demo.client.role.dto.query;

import lombok.*;
import org.ylzl.eden.cola.dto.PageQuery;

import java.io.Serializable;

/**
 * 角色条件分页查询
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
@Data
public class ListRoleByPageQry extends PageQuery implements Serializable {

	/** 角色编码 */
	private String code;

	/** 角色名称 */
	private String name;

	/** 状态 */
	private Integer status;

}
