package org.ylzl.eden.demo.adapter.role.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.ylzl.eden.cola.dto.MultiResponse;
import org.ylzl.eden.cola.dto.PageResponse;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.cola.dto.SingleResponse;
import org.ylzl.eden.demo.adapter.constant.API;
import org.ylzl.eden.demo.client.menu.dto.MenuTreeDTO;
import org.ylzl.eden.demo.client.permission.dto.PermissionDTO;
import org.ylzl.eden.demo.client.role.api.RoleService;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.client.role.dto.command.*;
import org.ylzl.eden.demo.client.role.dto.query.ListRoleByPageQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleByIdQry;
import org.ylzl.eden.demo.client.role.dto.query.RoleMenusQry;
import org.ylzl.eden.demo.client.role.dto.query.RolePermissionsQry;

import javax.validation.Valid;

/**
 * 角色领域控制器
 * （注：GET /api/roles 分页查询 与 POST /api/roles/{id}/clone 角色克隆 预留给 E1 路线 A 实战亲手扩展）
 */
@Slf4j
@RequestMapping(API.WEB_API_PATH + "/roles")
@RestController
public class RoleController {

	@Autowired
	private RoleService roleService;

	@PostMapping
	public Response createRole(@Valid @RequestBody RoleAddCmd cmd) {
		return roleService.createRole(cmd);
	}

	@PutMapping("/{id}")
	public Response modifyRole(@PathVariable Long id, @Valid @RequestBody RoleModifyCmd cmd) {
		cmd.setId(id);
		return roleService.modifyRole(cmd);
	}

	@PutMapping("/{id}/enable")
	public Response enableRole(@PathVariable Long id) {
		return roleService.enableRole(RoleStatusCmd.builder().id(id).build());
	}

	@PutMapping("/{id}/disable")
	public Response disableRole(@PathVariable Long id) {
		return roleService.disableRole(RoleStatusCmd.builder().id(id).build());
	}

	@DeleteMapping("/{id}")
	public Response removeRole(@PathVariable Long id) {
		return roleService.removeRole(RoleRemoveCmd.builder().id(id).build());
	}

	@PutMapping("/{id}/permissions")
	public Response assignPermissions(@PathVariable Long id, @RequestBody RoleAssignPermissionsCmd cmd) {
		cmd.setRoleId(id);
		return roleService.assignPermissions(cmd);
	}

	@PutMapping("/{id}/menus")
	public Response assignMenus(@PathVariable Long id, @RequestBody RoleAssignMenusCmd cmd) {
		cmd.setRoleId(id);
		return roleService.assignMenus(cmd);
	}

	@GetMapping("/{id}")
	public SingleResponse<RoleDTO> getRoleById(@PathVariable Long id) {
		return roleService.getRoleById(RoleByIdQry.builder().id(id).build());
	}

	@GetMapping("/{id}/permissions")
	public MultiResponse<PermissionDTO> getRolePermissions(@PathVariable Long id) {
		return roleService.getRolePermissions(RolePermissionsQry.builder().roleId(id).build());
	}

	@GetMapping("/{id}/menus")
	public MultiResponse<MenuTreeDTO> getRoleMenus(@PathVariable Long id) {
		return roleService.getRoleMenus(RoleMenusQry.builder().roleId(id).build());
	}

	/**
	 * 分页查询角色列表
	 *
	 * @param qry 分页查询条件
	 * @return 角色分页列表
	 */
	@GetMapping
	public PageResponse<RoleDTO> listRoleByPage(@Valid @ModelAttribute ListRoleByPageQry qry) {
		return roleService.listRoleByPage(qry);
	}
}
