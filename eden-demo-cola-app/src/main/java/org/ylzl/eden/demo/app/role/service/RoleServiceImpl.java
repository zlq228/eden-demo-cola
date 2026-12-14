package org.ylzl.eden.demo.app.role.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.app.role.executor.command.RoleAddCmdExe;
import org.ylzl.eden.demo.client.role.api.RoleService;
import org.ylzl.eden.demo.client.role.dto.command.RoleAddCmd;

/**
 * 角色应用服务实现
 *
 */
@Slf4j
@Service("roleService")
public class RoleServiceImpl implements RoleService {

	@Autowired
	private RoleAddCmdExe roleAddCmdExe;

	/**
	 * 创建角色
	 *
	 * @param cmd 创建角色指令
	 * @return 响应结果
	 */
	@Transactional(rollbackFor = Exception.class)
	@Override
	public Response createRole(RoleAddCmd cmd) {
		return roleAddCmdExe.execute(cmd);
	}
}
