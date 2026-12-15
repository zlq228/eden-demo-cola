package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.command.RoleAddCmd;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.demo.domain.role.valueobject.RoleCode;
import org.ylzl.eden.demo.domain.role.valueobject.RoleName;
import org.ylzl.eden.spring.framework.error.ClientAssert;

@Component
public class RoleAddCmdExe {

	@Autowired
	private RoleGateway roleGateway;

	/**
	 * 执行新增角色指令
	 *
	 * @param cmd 新增角色指令
	 * @return 响应结果
	 */
	public Response execute(RoleAddCmd cmd) {
		RoleCode code = RoleCode.of(cmd.getCode());
		ClientAssert.isTrue(!roleGateway.existsByCode(code),
			RoleErrorCode.ROLE_CODE_EXISTS, "角色编码已存在");

		RoleName name = RoleName.of(cmd.getName());
		Role role = Role.create(code, name, cmd.getDescription(), cmd.getSort());
		roleGateway.save(role);
		return Response.buildSuccess();
	}
}
