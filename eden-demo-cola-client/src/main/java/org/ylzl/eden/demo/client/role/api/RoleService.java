package org.ylzl.eden.demo.client.role.api;

import org.ylzl.eden.cola.dto.MultiResponse;
import org.ylzl.eden.cola.dto.PageResponse;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.cola.dto.SingleResponse;
import org.ylzl.eden.demo.client.menu.dto.MenuTreeDTO;
import org.ylzl.eden.demo.client.permission.dto.PermissionDTO;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.client.role.dto.command.*;
import org.ylzl.eden.demo.client.role.dto.query.ListRoleByPageQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleByIdQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleMenusQry;
import org.ylzl.eden.demo.client.role.dto.query.RolePermissionsQry;

import javax.validation.Valid;

/**
 * 角色领域业务接口
 * （注：listRoleByPage 与 cloneRole 预留给 E1 路线 A 实战亲手扩展）
 */
public interface RoleService {

	Response createRole(@Valid RoleAddCmd cmd);

	Response modifyRole(@Valid RoleModifyCmd cmd);

	Response enableRole(@Valid RoleStatusCmd cmd);

	Response disableRole(@Valid RoleStatusCmd cmd);

	Response removeRole(@Valid RoleRemoveCmd cmd);

	Response assignPermissions(@Valid RoleAssignPermissionsCmd cmd);

	Response assignMenus(@Valid RoleAssignMenusCmd cmd);

	SingleResponse<RoleDTO> getRoleById(@Valid RoleByIdQry qry);

	MultiResponse<PermissionDTO> getRolePermissions(@Valid RolePermissionsQry qry);

	MultiResponse<MenuTreeDTO> getRoleMenus(@Valid RoleMenusQry qry);

	PageResponse<RoleDTO> listRoleByPage(@Valid ListRoleByPageQry qry);
}
