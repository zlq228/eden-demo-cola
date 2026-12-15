package org.ylzl.eden.demo.client.role.dto.command;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 角色分配权限指令
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleAssignPermissionsCmd implements Serializable {

	/** 角色ID */
	private Long roleId;

	/** 权限ID列表（空列表表示清空） */
	private List<Long> permissionIds;
}
