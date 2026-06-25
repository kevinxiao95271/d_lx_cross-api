package com.lx.cross.module.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import cn.hutool.core.collection.CollUtil;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "菜单管理")
@RestController
@RequestMapping("/api/sys/menu")
@RequiredArgsConstructor
@RequirePermission
public class SysMenuController {

    private final SysMenuMapper menuMapper;

    @ApiOperation("查询")
    @GetMapping("/list")
    public Result<?> list() {
        return Result.ok(menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort)));
    }

    @ApiOperation("查询")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree() {
        List<SysMenu> all = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort));
        List<Map<String, Object>> roots = new ArrayList<>();
        Map<Long, Map<String, Object>> map = new LinkedHashMap<>();

        for (SysMenu m : all) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", m.getId());
            node.put("parentId", m.getParentId());
            node.put("name", m.getMenuName());
            node.put("type", m.getMenuType());
            node.put("perms", m.getPerms());
            node.put("path", m.getPath());
            node.put("icon", m.getIcon());
            node.put("sort", m.getSort());
            node.put("visible", m.getVisible());
            node.put("children", new ArrayList<>());
            map.put(m.getId(), node);
        }

        for (SysMenu m : all) {
            Map<String, Object> node = map.get(m.getId());
            if (m.getParentId() == 0 || !map.containsKey(m.getParentId())) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) map.get(m.getParentId()).get("children");
                children.add(node);
            }
        }

        return Result.ok(roots);
    }

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<SysMenu>> page(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        Page<SysMenu> p = menuMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @ApiOperation("查询")
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.ok(menuMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuMapper.insert(menu);
        return Result.ok();
    }

    @ApiOperation("查询")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        menuMapper.updateById(menu);
        return Result.ok();
    }

    @ApiOperation("查询")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuMapper.deleteById(id);
        return Result.ok();
    }
}
