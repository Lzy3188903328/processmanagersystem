package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.dto.DirectoryCreateRequest;
import com.ghql.process_manager.entity.FileDirectory;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.FileDirectoryMapper;
import com.ghql.process_manager.mapper.FileInfoMapper;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectoryService {

    private final FileDirectoryMapper fileDirectoryMapper;
    private final FileInfoMapper fileInfoMapper;
    private final SecurityUtil securityUtil;

    public List<FileDirectory> listByDepartment(Long departmentId) {
        User currentUser = securityUtil.getCurrentUser();
        Long deptId = departmentId;
        if (deptId == null) {
            deptId = currentUser.getDepartmentId();
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(deptId)) {
            throw new BusinessException("无权查看其他部门目录");
        }
        LambdaQueryWrapper<FileDirectory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileDirectory::getDepartmentId, deptId);
        wrapper.orderByAsc(FileDirectory::getSortOrder);
        wrapper.orderByAsc(FileDirectory::getId);
        return fileDirectoryMapper.selectList(wrapper);
    }

    public FileDirectory create(DirectoryCreateRequest request) {
        User currentUser = securityUtil.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException("未登录");
        }

        Long deptId = request.getDepartmentId();
        if (deptId == null) {
            deptId = currentUser.getDepartmentId();
        }

        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(deptId)) {
            throw new BusinessException("只能在自己部门创建目录");
        }

        // 检查同级下是否有同名目录
        LambdaQueryWrapper<FileDirectory> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(FileDirectory::getDepartmentId, deptId);
        checkWrapper.eq(FileDirectory::getDirectoryName, request.getDirectoryName());
        if (request.getParentId() != null) {
            checkWrapper.eq(FileDirectory::getParentId, request.getParentId());
        } else {
            checkWrapper.isNull(FileDirectory::getParentId);
        }
        if (fileDirectoryMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("同级目录下已存在同名目录");
        }

        FileDirectory directory = new FileDirectory();
        directory.setDirectoryName(request.getDirectoryName());
        directory.setParentId(request.getParentId());
        directory.setDepartmentId(deptId);
        directory.setCreatorId(currentUser.getId());
        directory.setCreatorName(currentUser.getRealName());
        directory.setSortOrder(0);
        fileDirectoryMapper.insert(directory);
        return directory;
    }

    public void update(Long id, String directoryName) {
        User currentUser = securityUtil.getCurrentUser();
        FileDirectory dir = fileDirectoryMapper.selectById(id);
        if (dir == null) {
            throw new BusinessException("目录不存在");
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(dir.getDepartmentId())) {
            throw new BusinessException("无权修改该目录");
        }

        // 检查同级下是否有同名目录
        LambdaQueryWrapper<FileDirectory> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(FileDirectory::getDepartmentId, dir.getDepartmentId());
        checkWrapper.eq(FileDirectory::getDirectoryName, directoryName);
        checkWrapper.ne(FileDirectory::getId, id);
        if (dir.getParentId() != null) {
            checkWrapper.eq(FileDirectory::getParentId, dir.getParentId());
        } else {
            checkWrapper.isNull(FileDirectory::getParentId);
        }
        if (fileDirectoryMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("同级目录下已存在同名目录");
        }

        dir.setDirectoryName(directoryName);
        fileDirectoryMapper.updateById(dir);
    }

    public void delete(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        FileDirectory dir = fileDirectoryMapper.selectById(id);
        if (dir == null) {
            throw new BusinessException("目录不存在");
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(dir.getDepartmentId())) {
            throw new BusinessException("无权删除该目录");
        }

        // 检查是否有子目录
        LambdaQueryWrapper<FileDirectory> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(FileDirectory::getParentId, id);
        if (fileDirectoryMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("该目录下有子目录，不能删除");
        }

        // 检查目录下是否有文件
        LambdaQueryWrapper<FileInfo> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(FileInfo::getDirectoryId, id);
        if (fileInfoMapper.selectCount(fileWrapper) > 0) {
            throw new BusinessException("该目录下有文件，不能删除");
        }

        fileDirectoryMapper.deleteById(id);
    }
}
