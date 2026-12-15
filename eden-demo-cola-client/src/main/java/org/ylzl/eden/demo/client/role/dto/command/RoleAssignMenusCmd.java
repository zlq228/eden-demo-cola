package org.ylzl.eden.demo.client.role.dto.command;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 角色分配菜单指令
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleAssignMenusCmd implements Serializable {

	/** 角色ID */
	private Long roleId;

	/** 菜单ID列表（空列表表示清空） */
	private List<Long> menuIds;
}
