package org.ylzl.eden.demo.app.role.executor.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.MultiResponse;
import org.ylzl.eden.demo.app.permission.assembler.PermissionAssembler;
import org.ylzl.eden.demo.client.permission.dto.PermissionDTO;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.query.RolePermissionsQry;
import org.ylzl.eden.demo.domain.permission.entity.Permission;
import org.ylzl.eden.demo.domain.permission.gateway.PermissionGateway;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

import java.util.Collections;
import java.util.List;

/**
 * 查询角色权限列表执行器
 */
@Component
public class RolePermissionsQryExe {

	@Autowired
	private RoleGateway roleGateway;
	@Autowired
	private PermissionGateway permissionGateway;
	@Autowired
	private PermissionAssembler permissionAssembler;

	public MultiResponse<PermissionDTO> execute(RolePermissionsQry qry) {
		ClientAssert.isTrue(roleGateway.findById(qry.getRoleId()).isPresent(),
			RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");

		List<Long> permissionIds = roleGateway.findPermissionIdsByRoleId(qry.getRoleId());
		if (permissionIds == null || permissionIds.isEmpty()) {
			return MultiResponse.of(Collections.emptyList());
		}

		List<Permission> permissions = permissionGateway.findByIds(permissionIds);
		return MultiResponse.of(permissionAssembler.toDTOList(permissions));
	}
}
