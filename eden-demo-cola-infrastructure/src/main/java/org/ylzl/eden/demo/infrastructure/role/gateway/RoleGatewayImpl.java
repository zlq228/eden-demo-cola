package org.ylzl.eden.demo.infrastructure.role.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.demo.infrastructure.role.database.RoleMapper;
import org.ylzl.eden.demo.infrastructure.role.database.convertor.RoleConvertor;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;

import java.util.List;

@Repository
public class RoleGatewayImpl implements RoleGateway {

	@Autowired
	private RoleConvertor roleConvertor;
	@Autowired
	private RoleMapper roleMapper;

	@Override
	public void save(Role role) {
		RoleDO roleDO = roleConvertor.toDataObject(role);
		if (role.getId() == null) {
			roleMapper.insert(roleDO);
		} else {
			roleMapper.updateById(roleDO);
		}
	}

	@Override
	public List<Role> findByIds(List<Long> ids) {
		return List.of();
	}

	@Override
	public boolean isUsedByUser(Long roleId) {
		return false;
	}

	@Override
	public List<Long> findPermissionIdsByRoleId(Long roleId) {
		return List.of();
	}

	@Override
	public List<Long> findMenuIdsByRoleId(Long roleId) {
		return List.of();
	}


}
