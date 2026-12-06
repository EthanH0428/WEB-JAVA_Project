package kr.ac.kopo.imjang.common;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** 서버 시작 시 JSP에서 쓸 코드 목록을 application 영역에 올린다. 예: ${applicationScope.propertyTypes} */
@WebListener
public class AppInitListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		ServletContext ctx = sce.getServletContext();
		ctx.setAttribute("propertyTypes", Codes.PROPERTY_TYPES);
		ctx.setAttribute("dealTypes", Codes.DEAL_TYPES);
		ctx.setAttribute("visitStatuses", Codes.VISIT_STATUSES);
		ctx.setAttribute("purposes", Codes.PURPOSES);
		ctx.setAttribute("categories", Codes.CATEGORIES);
		ctx.setAttribute("noticeCategories", Codes.NOTICE_CATEGORIES);
		ctx.setAttribute("kakaoJsKey", AppConfig.kakaoJsKey());
	}
}
