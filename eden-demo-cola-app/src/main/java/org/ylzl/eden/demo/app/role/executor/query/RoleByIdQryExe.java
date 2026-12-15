package org.ylzl.eden.demo.app.role.executor.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.SingleResponse;
import org.ylzl.eden.demo.app.role.assembler.RoleAssembler;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.client.role.dto.query.RoleByIdQry;
import org.ylzl.eden.demo.infrastructure.role.database.RoleMapper;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;
import org.ylzl.eden.spring.framework.error.ClientAssert;

/**
 * 按ID查询角色详情执行器（CQRS 读直通）
 */
@Component
public class RoleByIdQryExe {

	@Autowired
	private RoleMapper roleMapper;
	@Autowired
	private RoleAssembler roleAssembler;

	public SingleResponse<RoleDTO> execute(RoleByIdQry qry) {
		RoleDO roleDO = roleMapper.selectById(qry.getId());
		ClientAssert.notNull(roleDO, RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");
		return SingleResponse.of(roleAssembler.toDTO(roleDO));
	}
}
