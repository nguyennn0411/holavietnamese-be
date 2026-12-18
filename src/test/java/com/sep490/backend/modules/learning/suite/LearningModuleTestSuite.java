package com.sep490.backend.modules.learning.suite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/** One-click IntelliJ suite for every course and learning flow owned by this module. */
@Suite
@SuiteDisplayName("Learning module: unit and integration tests")
@SelectPackages({"com.sep490.backend.modules.learning", "com.sep490.backend.integration"})
@IncludeClassNamePatterns(".*Tests?")
class LearningModuleTestSuite {}
