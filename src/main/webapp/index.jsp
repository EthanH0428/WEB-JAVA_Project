<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 첫 접속: 메인으로 보내고, 로그인하지 않았으면 필터가 로그인 화면으로 보낸다 --%>
<c:redirect url="/main.do" />
