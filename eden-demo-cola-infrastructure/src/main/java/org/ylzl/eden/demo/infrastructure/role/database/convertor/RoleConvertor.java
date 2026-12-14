/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.ylzl.eden.demo.infrastructure.role.database.convertor;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;

/**
 * 角色领域实体转换器（E1 实战挖空骨架：仅保留 UserGatewayImpl 编译依赖的 toEntity 签名）
 *
 * @author <a href="mailto:shiyindaxiaojie@gmail.com">gyl</a>
 * @since 2.4.x
 */
@Mapper(componentModel = "spring",
	nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
	nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleConvertor {

	/**
	 * 数据对象转领域实体（跨聚合 UserGatewayImpl 依赖签名）
	 *
	 * @param roleDO 角色数据对象
	 * @return 角色实体
	 */
	default Role toEntity(RoleDO roleDO) {
		throw new UnsupportedOperationException("TODO(E1): 请按 E1 PRD 实现 RoleDO <-> Role 双向转换");
	}

	/**
	 * 领域实体转数据对象
	 * @param role
	 * @return
	 */
	RoleDO toDataObject(Role role);
}
