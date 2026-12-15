package org.ylzl.eden.demo.client.role.dto.command;

import lombok.*;

import java.io.Serializable;

/**
 * 修改角色指令
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleModifyCmd implements Serializable {

	/** 角色ID */
	private Long id;

	/** 角色名称（选填，非 null 时更新） */
	private String name;

	/** 角色描述（选填） */
	private String description;

	/** 排序（选填，非 null 时更新） */
	private Integer sort;
}
