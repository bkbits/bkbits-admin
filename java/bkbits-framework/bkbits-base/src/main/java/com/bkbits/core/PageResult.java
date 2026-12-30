package com.bkbits.core;

import com.easy.query.core.api.pagination.EasyPageResult;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应结果。
 *
 * @param <T> 行数据类型
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class PageResult<T> implements Serializable, ErrorCodes {

    /**
     * 是否成功
     */
    private boolean ok = false;

    /**
     * 状态码
     */
    private int code = Result.CODE_FAILURE;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 业务数据
     */
    private List<T> data;

    /**
     * 总数据条数
     */
    private Long total;

    /**
     * easyQuery结果构造PageResult
     *
     * @param easyPageResult easyquery返回的分页结果
     * @param <T>            类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(EasyPageResult<T> easyPageResult) {
        return page(easyPageResult.getTotal(), easyPageResult.getData());
    }

    /**
     * 构造成功分页结果。
     *
     * @param total 总记录数
     * @param rows  当前页数据
     * @return 成功分页结果，code=200，data 包含分页信息
     */
    public static <T> PageResult<T> page(long total, List<T> rows) {
        PageResult<T> result = new PageResult<>();
        result.setOk(true);
        result.setCode(Result.CODE_SUCCESS);
        result.setTotal(total);
        result.setData(rows);
        return result;
    }

    /**
     * 构造失败结果（默认状态码 500）。
     *
     * @return 失败分页结果，code=500，message=操作失败
     */
    public static <T> PageResult<T> fail() {
        return fail("操作失败");
    }

    /**
     * 构造失败结果（带提示，默认状态码 500）。
     *
     * @param message 提示信息
     * @return 失败分页结果，code=500
     */
    public static <T> PageResult<T> fail(String message) {
        return fail(Result.CODE_FAILURE, message);
    }

    /**
     * 构造失败结果（带状态码与提示）。
     *
     * @param code    状态码
     * @param message 提示信息
     * @return 失败分页结果
     */
    public static <T> PageResult<T> fail(int code, String message) {
        PageResult<T> result = new PageResult<>();
        result.setOk(false);
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
