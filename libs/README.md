# 构建用依赖

源码构建需要在当前文件夹放入以下模组文件。它们只用于编译，不会打包进发布 jar，也不建议提交到仓库：

- `ageofmythology-0.3.1-all.jar`
- `curios-forge-5.14.1+1.20.1.jar`
- `irons_spellbooks-1.20.1-3.15.6.jar`

放入后运行：

```text
gradlew.bat build
```

构建结果位于 `build/libs/playertuner-2.0.0.jar`。
