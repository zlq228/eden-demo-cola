package org.ylzl.eden.demo.client.role.dto.command;

import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 新增角色指令
 *
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleAddCmd {

	/**
	 * 角色编码
	 */
	@NotBlank(message = "角色编码不能为空")
	private String code;

	/**
	 * 角色名称
	 */
	@NotBlank(message = "角色名称不能为空")
	private String name;

	/**
	 * 角色描述
	 */
	private String description;

	/**
	 * 排序
	 */
	private Integer sort;

}
