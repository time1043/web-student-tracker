# JSP i18n 配置指南

## 1. 创建资源包文件

在 `src/main/resources/i18n/` 目录下创建 properties 文件：

**默认（英文）** - `mylabels.properties`：
```properties
label.greeting=Howdy
label.firstname=First Name
label.lastname=Last Name
label.welcome=Welcome to the training class.
```

**西班牙语** - `mylabels_es_ES.properties`：
```properties
label.greeting=Hola
label.firstname=Nombre de pila
label.lastname=Apellido
label.welcome=Bienvenido a la clase de formacion.
```

**德语** - `mylabels_de_DE.properties`：
```properties
label.greeting=Hallo
label.firstname=Vorname
label.lastname=Nachname
label.welcome=Willkommen in der Ausbildung Klasse.
```

文件命名规则：`基础名_语言代码_国家代码.properties`

## 2. 在 JSP 中导入 JSTL 标签

```jsp
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
```

## 3. 设置 Locale 并加载资源包

```jsp
<c:set var="theLocale"
       value="${not empty param.theLocale ? param.theLocale : pageContext.request.locale}"
       scope="session"/>
<fmt:setLocale value="${theLocale}"/>
<fmt:setBundle basename="i18n.mylabels"/>
```

- `c:set` - 将语言偏好存储到 session（从 URL 参数或浏览器默认值获取）
- `fmt:setLocale` - 为 i18n 标签设置区域
- `fmt:setBundle` - 加载资源包（路径：`i18n/mylabels`）

## 4. 显示国际化文本

```jsp
<fmt:message key="label.greeting"/>
<fmt:message key="label.firstname"/>
<fmt:message key="label.lastname"/>
<fmt:message key="label.welcome"/>
```

## 5. 语言切换器

```jsp
<a href="page.jsp?theLocale=en_US">English</a> |
<a href="page.jsp?theLocale=de_DE">German</a> |
<a href="page.jsp?theLocale=es_ES">Spanish</a>
```

## 目录结构

```
src/main/resources/
└── i18n/
    ├── mylabels.properties          # 默认
    ├── mylabels_es_ES.properties    # 西班牙语
    └── mylabels_de_DE.properties    # 德语
```
