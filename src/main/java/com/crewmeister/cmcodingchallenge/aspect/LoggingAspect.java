package com.crewmeister.cmcodingchallenge.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class LoggingAspect {


	@Pointcut("execution(public * com.crewmeister.cmcodingchallenge..*(..))")
	public void publicMethods() {
	}

	@Before("publicMethods()")
	public void logMethodEntry(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		Object[] args = joinPoint.getArgs();
		log.info("Entering method: {} with arguments: {}", methodName, args);
	}

	@AfterReturning(pointcut = "publicMethods()", returning = "result")
	public void logMethodExit(JoinPoint joinPoint, Object result) {
		String methodName = joinPoint.getSignature().getName();
		log.info("Exiting method: {} with result: {}", methodName, result);
	}

	@After("publicMethods()")
	public void logMethodExitVoid(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		log.info("Exiting method: {}", methodName);
	}
}