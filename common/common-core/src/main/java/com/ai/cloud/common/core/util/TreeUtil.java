package com.ai.cloud.common.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 通用树形结构构建工具
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public class TreeUtil {

    /**
     * 构建树形结构
     *
     * @param list          平铺列表
     * @param getId         获取 ID 的函数
     * @param getParentId   获取父 ID 的函数
     * @param isRoot        判断是否为根节点的函数 (例如: id -> id == 0 || id == null)
     * @param setChildren   设置子节点的函数
     * @param <T>           节点类型
     * @param <ID>          ID 类型
     * @return 树形结构列表
     */
    public static <T, ID> List<T> buildTree(
            List<T> list,
            Function<T, ID> getId,
            Function<T, ID> getParentId,
            Predicate<ID> isRoot,
            BiConsumer<T, List<T>> setChildren) {

        List<T> result = new ArrayList<>();

        // 1. 找到所有根节点
        for (T item : list) {
            if (isRoot.test(getId.apply(item))) {
                result.add(item);
            }
        }

        // 2. 递归构建树
        for (T root : result) {
            buildChildren(root, list, getId, getParentId, setChildren);
        }

        return result;
    }

    private static <T, ID> void buildChildren(
            T parent,
            List<T> list,
            Function<T, ID> getId,
            Function<T, ID> getParentId,
            BiConsumer<T, List<T>> setChildren) {

        ID parentId = getId.apply(parent);
        List<T> children = new ArrayList<>();

        for (T item : list) {
            if (parentId.equals(getParentId.apply(item))) {
                children.add(item);
            }
        }

        if (!children.isEmpty()) {
            setChildren.accept(parent, children);
            for (T child : children) {
                buildChildren(child, list, getId, getParentId, setChildren);
            }
        }
    }
}
