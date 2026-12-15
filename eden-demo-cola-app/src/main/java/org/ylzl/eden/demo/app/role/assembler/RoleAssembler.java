package org.ylzl.eden.demo.app.role.assembler;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;

import java.util.List;

/**
 * 角色视图组装器
 * （注：toDTOList 与 Role -> RoleDTO 留给 E1 路线 A 做 listRoleByPage / cloneRole 时自行扩展）
 */
@Mapper(componentModel = "spring",
	nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
	nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleAssembler {

	/**
	 * 数据对象转 DTO（供 CQRS 读直通使用）
	 */
	RoleDTO toDTO(RoleDO dataObject);

	/**
	 * 数据对象列表转DTO列表
	 *
	 * @param dataObjectList 数据对象列表
	 * @return DTO列表
	 */
    List<RoleDTO> toDTOList(List<RoleDO> dataObjectList);
}
