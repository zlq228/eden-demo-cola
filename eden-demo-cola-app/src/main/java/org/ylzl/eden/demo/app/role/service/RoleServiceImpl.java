package org.ylzl.eden.demo.app.role.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.ylzl.eden.cola.dto.MultiResponse;
import org.ylzl.eden.cola.dto.PageResponse;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.cola.dto.SingleResponse;
import org.ylzl.eden.demo.app.role.executor.command.*;
import org.ylzl.eden.demo.app.role.executor.query.ListRoleByPageQryExe;
import org.ylzl.eden.demo.app.role.executor.query.RoleByIdQryExe;
import org.ylzl.eden.demo.app.role.executor.query.RoleMenusQryExe;
import org.ylzl.eden.demo.app.role.executor.query.RolePermissionsQryExe;
import org.ylzl.eden.demo.client.menu.dto.MenuTreeDTO;
import org.ylzl.eden.demo.client.permission.dto.PermissionDTO;
import org.ylzl.eden.demo.client.role.api.RoleService;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.client.role.dto.command.*;
import org.ylzl.eden.demo.client.role.dto.query.ListRoleByPageQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleByIdQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleMenusQry;
import org.ylzl.eden.demo.client.role.dto.query.RolePermissionsQry;

/**
 * 角色应用服务实现
 * （注：listRoleByPage 与 cloneRole 预留给 E1 路线 A 实战亲手扩展）
 */
@Slf4j
@Service("roleService")
public class RoleServiceImpl implements RoleService {

	@Autowired
	private RoleAddCmdExe roleAddCmdExe;
	@Autowired
	private RoleModifyCmdExe roleModifyCmdExe;
	@Autowired
	private RoleEnableCmdExe roleEnableCmdExe;
	@Autowired
	private RoleDisableCmdExe roleDisableCmdExe;
	@Autowired
	private RoleRemoveCmdExe roleRemoveCmdExe;
	@Autowired
	private RoleAssignPermissionsCmdExe roleAssignPermissionsCmdExe;
	@Autowired
	private RoleAssignMenusCmdExe roleAssignMenusCmdExe;
	@Autowired
	private RoleByIdQryExe roleByIdQryExe;
	@Autowired
	private RolePermissionsQryExe rolePermissionsQryExe;
	@Autowired
	private RoleMenusQryExe roleMenusQryExe;
	@Autowired
	private ListRoleByPageQryExe listRoleByPageQryExe;

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response createRole(RoleAddCmd cmd) {
		return roleAddCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response modifyRole(RoleModifyCmd cmd) {
		return roleModifyCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response enableRole(RoleStatusCmd cmd) {
		return roleEnableCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response disableRole(RoleStatusCmd cmd) {
		return roleDisableCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response removeRole(RoleRemoveCmd cmd) {
		return roleRemoveCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response assignPermissions(RoleAssignPermissionsCmd cmd) {
		return roleAssignPermissionsCmdExe.execute(cmd);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response assignMenus(RoleAssignMenusCmd cmd) {
		return roleAssignMenusCmdExe.execute(cmd);
	}

	@Override
	public SingleResponse<RoleDTO> getRoleById(RoleByIdQry qry) {
		return roleByIdQryExe.execute(qry);
	}

	@Override
	public MultiResponse<PermissionDTO> getRolePermissions(RolePermissionsQry qry) {
		return rolePermissionsQryExe.execute(qry);
	}

	@Override
	public MultiResponse<MenuTreeDTO> getRoleMenus(RoleMenusQry qry) {
		return roleMenusQryExe.execute(qry);
	}

	@Override
	public PageResponse<RoleDTO> listRoleByPage(ListRoleByPageQry qry) {
		return listRoleByPageQryExe.execute(qry);
	}
}
