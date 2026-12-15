package org.ylzl.eden.demo.client.role.dto.query;

import lombok.*;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 查询角色权限列表
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RolePermissionsQry implements Serializable {

	/** 角色ID */
	@NotNull(message = "角色ID不能为空")
	private Long roleId;
}
