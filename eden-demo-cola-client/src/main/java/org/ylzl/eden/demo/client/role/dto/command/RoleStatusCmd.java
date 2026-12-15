package org.ylzl.eden.demo.client.role.dto.command;

import lombok.*;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 角色状态变更指令（启用/禁用）
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleStatusCmd implements Serializable {

	/** 角色ID */
	@NotNull(message = "角色ID不能为空")
	private Long id;
}
