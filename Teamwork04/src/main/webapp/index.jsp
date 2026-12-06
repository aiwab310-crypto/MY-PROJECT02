<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
    // トップページ（/Teamwork04/）にアクセスしたら物件一覧へ移動する
    response.sendRedirect(request.getContextPath() + "/PropertyListController");
%>
