package org.ygm.user.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.excel.utils.ExcelUtil;
import org.ygm.user.domain.vo.UserVo;
import org.ygm.user.domain.bo.UserBo;
import org.ygm.user.service.IUserService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 用户基础信息
 * 前端访问路由地址为:/user/users
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController extends BaseController {

    private final IUserService usersService;

    /**
     * 查询用户基础信息列表
     */
    @SaCheckPermission("user:users:list")
    @GetMapping("/list")
    public TableDataInfo<UserVo> list(UserBo bo, PageQuery pageQuery) {
        return usersService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出用户基础信息列表
     */
    @SaCheckPermission("user:users:export")
    @Log(title = "用户基础信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(UserBo bo, HttpServletResponse response) {
        List<UserVo> list = usersService.queryList(bo);
        ExcelUtil.exportExcel(list, "用户基础信息", UserVo.class, response);
    }

    /**
     * 获取用户基础信息详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("user:users:query")
    @GetMapping("/{id}")
    public R<UserVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable("id") Long id) {
        return R.ok(usersService.queryById(id));
    }

    /**
     * 新增用户基础信息
     */
    @SaCheckPermission("user:users:add")
    @Log(title = "用户基础信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody UserBo bo) {
        return toAjax(usersService.insertByBo(bo));
    }

    /**
     * 修改用户基础信息
     */
    @SaCheckPermission("user:users:edit")
    @Log(title = "用户基础信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody UserBo bo) {
        return toAjax(usersService.updateByBo(bo));
    }

    /**
     * 删除用户基础信息
     *
     * @param ids 主键串
     */
    @SaCheckPermission("user:users:remove")
    @Log(title = "用户基础信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable("ids") Long[] ids) {
        return toAjax(usersService.deleteWithValidByIds(List.of(ids), true));
    }
}
