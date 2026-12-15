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
}
