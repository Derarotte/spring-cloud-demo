package com.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order>{
 
 @Select("SELECT * FROM orders WHERE user_id = #{userId} AND deleted = 0 ORDER BY created_time DESC")
 List<Order> findByUserId(Long userId);
 
 @Select("SELECT * FROM orders WHERE order_no = #{orderNo} AND deleted = 0")
 Order findByOrderNo(String orderNo);
 
 @Select("SELECT * FROM orders WHERE status = #{status} AND deleted = 0 ORDER BY created_time DESC")
 List<Order> findByStatus(Integer status);
}