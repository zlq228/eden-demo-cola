package org.ylzl.eden.demo.client.role.constant;

/**
 * 角色业务错误码
 */
public interface RoleErrorCode {

	/** 角色不存在 */
	String ROLE_NOT_FOUND = "ROLE-404";

	/** 角色编码不能为空 */
	String ROLE_CODE_BLANK = "ROLE-001";

	/** 角色编码格式不正确 */
	String ROLE_CODE_INVALID = "ROLE-002";

	/** 角色名称不能为空 */
	String ROLE_NAME_BLANK = "ROLE-003";

	/** 角色名称长度不合法 */
	String ROLE_NAME_INVALID = "ROLE-004";

	/** 角色描述长度超限 */
	String ROLE_DESC_TOO_LONG = "ROLE-005";

	/** 角色排序不能为负数 */
	String ROLE_SORT_INVALID = "ROLE-006";

	/** 禁止手动创建系统保留编码角色 */
	String ROLE_CODE_RESERVED = "ROLE-007";

	/** 角色编码已存在 */
	String ROLE_CODE_EXISTS = "ROLE-008";

	/** 角色状态不能为空 */
	String ROLE_STATUS_BLANK = "ROLE-009";

	/** 角色状态不存在 */
	String ROLE_STATUS_NOT_EXISTS = "ROLE-010";

	/** 角色已处于启用状态 */
	String ROLE_ALREADY_ENABLED = "ROLE-011";

	/** 角色已处于禁用状态 */
	String ROLE_ALREADY_DISABLED = "ROLE-012";

	/** 系统内置角色禁止禁用 */
	String ROLE_SYSTEM_DISABLE_FORBIDDEN = "ROLE-013";

	/** 系统内置角色禁止删除 */
	String ROLE_SYSTEM_DELETE_FORBIDDEN = "ROLE-014";

	/** 启用状态的角色必须先禁用后才允许删除 */
	String ROLE_DELETE_REQUIRE_DISABLED = "ROLE-015";

	/** 角色正在被用户使用，无法删除 */
	String ROLE_IN_USE = "ROLE-016";

	/** 禁用状态的角色禁止分配权限或菜单 */
	String ROLE_DISABLED_ASSIGN_FORBIDDEN = "ROLE-017";

	/** 系统内置角色禁止清空全部权限 */
	String ROLE_SYSTEM_CLEAR_PERMISSIONS_FORBIDDEN = "ROLE-018";

	/** 分配列表中包含空元素 */
	String ROLE_ASSIGN_ITEM_NULL = "ROLE-019";

	/** 分配权限或菜单数量超过上限 */
	String ROLE_ASSIGN_LIMIT_EXCEEDED = "ROLE-020";

	/** 分配的权限不存在 */
	String ROLE_PERMISSION_NOT_FOUND = "ROLE-021";

	/** 分配的菜单不存在 */
	String ROLE_MENU_NOT_FOUND = "ROLE-022";

	/** 隐藏状态的菜单禁止分配给角色 */
	String ROLE_MENU_HIDDEN_FORBIDDEN = "ROLE-023";

	/** 分页参数不合法（供 E1 路线 A listRoleByPage 使用） */
	String ROLE_PAGE_PARAM_INVALID = "ROLE-024";

	/** 系统内置角色禁止克隆（供 E1 路线 A cloneRole 使用） */
	String ROLE_SYSTEM_CLONE_FORBIDDEN = "ROLE-025";
}
