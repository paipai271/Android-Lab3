# Android 界面组件实验（实验三）实验报告

> 课程：移动软件开发　|　实验：Android 界面组件实验　|
>
> 工程目录：`test3`　|　包名：`com.example.test3`
>
> 运行环境：Android Studio + Gradle 9.5 + Android Gradle Plugin（compileSdk 37），JDK 11
>
> 实测设备：Pixel 9a 模拟器，Android 17（API 37）
>
> 本文档所有截图均为程序在模拟器上实际运行后截取。

---

## 一、实验目的

1. 掌握 `ListView` 与 `SimpleAdapter` 的数据绑定方式，理解列表项自定义布局的写法。
2. 掌握使用 `AlertDialog.Builder.setView()` 加载自定义布局，实现自定义对话框。
3. 掌握用 XML 资源定义选项菜单（含子菜单），并在 `onOptionsItemSelected` 中响应菜单事件。
4. 掌握上下文操作模式 `ActionMode` 与 `ListView` 多选、批量操作。
5. 掌握 `RecyclerView` + `Adapter` + `ViewHolder` 的列表实现与局部刷新机制。

## 二、实验内容

按照实验指导书，本次实验共 5 个功能模块，集中在一个工程内，由主界面与导航页串联：

| 序号 | 实验内容 | 对应界面 |
| --- | --- | --- |
| 实验一 | 用 `SimpleAdapter` 实现带图片的动物列表，点击弹 Toast 并发通知 | `MainActivity` |
| 实验二 | 自定义布局的 `AlertDialog`（登录框） | `DialogActivity` |
| 实验三 | 用 XML 定义选项菜单，控制测试文本的字号与颜色 | `MenuActivity` |
| 实验四 | `ListView` + `ActionMode` 上下文菜单，多选删除 | `ListActivity` |
| 实验五 | `RecyclerView` 实现列表，点击提示 + 新增记录即时刷新 | `RecyclerActivity` |

## 三、工程结构

```
test3/
├── app/src/main/
│   ├── java/com/example/test3/
│   │   ├── MainActivity.java              // 实验一：ListView + SimpleAdapter
│   │   ├── DialogActivity.java            // 实验二入口 + 各实验导航页
│   │   ├── MenuActivity.java              // 实验三：XML 选项菜单
│   │   ├── ListActivity.java              // 实验四：ActionMode 多选删除
│   │   ├── RecyclerActivity.java          // 实验五：RecyclerView
│   │   ├── AnimalRecyclerAdapter.java     // 实验五：Adapter + ViewHolder
│   │   ├── Animal.java                    // 实验五：数据实体
│   │   └── SystemBarInsets.java           // 系统栏内边距适配（Android 15+）
│   ├── res/layout/
│   │   ├── activity_main.xml / item_animal.xml
│   │   ├── activity_dialog.xml / dialog_login.xml
│   │   ├── activity_menu.xml
│   │   ├── activity_list.xml / item_list.xml
│   │   └── activity_recycler.xml / item_recycler_animal.xml
│   ├── res/menu/
│   │   ├── main_menu.xml                  // 实验三：字体大小 / 普通项 / 字体颜色
│   │   └── action_menu.xml                // 实验四：删除
│   ├── res/drawable/                      // lion、tiger、monkey、dog、cat、elephant
│   └── AndroidManifest.xml
└── docs/screenshots/                      // 本报告中全部运行截图
```

启动流程：`MainActivity`（实验一，Launcher）→ 底部按钮进入 `DialogActivity`（实验二 + 导航页）→ 分别进入实验三 / 四 / 五。

## 四、功能实现与运行结果

### 4.1 实验一：ListView 的用法（SimpleAdapter）

**要求**：利用 `SimpleAdapter` 实现带图标的动物列表；注意列表项布局；图片使用附件资源；使用 Toast 显示选中的列表项信息；单击列表项后发送一条通知，通知图标为应用程序图标，标题为列表项内容。

**实现要点**

- 数据源用 `List<HashMap<String, Object>>`，每个元素存放 `name`（名称）和 `img`（图片资源 id），与 `SimpleAdapter` 的 `from` / `to` 数组一一对应。
- 列表项布局 `item_animal.xml`：水平 `LinearLayout`，左侧 `TextView` 名称，右侧 `ImageView` 60dp×60dp，符合指导书中"名称在左、图片在右"的效果。
- 点击监听 `OnItemClickListener` 中取出当前项名称，先 Toast，再调用 `sendNotification(name)`。
- 通知通过 `NotificationManager` + `NotificationCompat.Builder` 发送；Android 8.0 起需要 `NotificationChannel`，代码中按版本判断创建；`setSmallIcon` 使用应用图标前景、`setLargeIcon` 使用启动图标位图，保证通知栏显示应用图标；通知 id 自增，连续点击不同动物不会被覆盖。

关键代码（`MainActivity`）：

```java
SimpleAdapter adapter = new SimpleAdapter(this, dataList, R.layout.item_animal,
        new String[]{"name", "img"}, new int[]{R.id.tv_name, R.id.iv_pic});
listView.setAdapter(adapter);

listView.setOnItemClickListener((parent, view, position, id) -> {
    String animalName = (String) ((HashMap) parent.getItemAtPosition(position)).get("name");
    Toast.makeText(this, "选中：" + animalName, Toast.LENGTH_SHORT).show();
    sendNotification(animalName);
});
```

```java
builder.setSmallIcon(R.drawable.ic_launcher_foreground)
       .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
       .setContentTitle(titleText)
       .setContentText("你点击了动物：" + titleText)
       .setAutoCancel(true);
notificationManager.notify(notifyId++, builder.build());
```

**运行结果**

列表界面：6 种动物，名称在左、图片在右，行高一致、分隔线清晰。

![实验一 列表界面](docs/screenshots/exp1_list.png)

点击"Elephant"后弹出 Toast，显示选中项名称：

![实验一 点击 Toast](docs/screenshots/exp1_toast.png)

同时通知栏收到通知，标题为列表项内容"Elephant"，图标为应用图标：

![实验一 通知](docs/screenshots/exp1_notification.png)

### 4.2 实验二：创建自定义布局的 AlertDialog

**要求**：创建一个自定义登录对话框布局，并调用 `AlertDialog.Builder` 的 `setView()` 把布局添加到对话框。

**实现要点**

- `dialog_login.xml` 完全自绘：顶部橙色（#F5A623）"ANDROID APP" 标题条，下方浅灰内容区，包含 `Username`、`Password` 两个 `EditText`（密码框 `inputType="textPassword"`）与 `Cancel`、`Sign in` 两个按钮。
- 点击"打开登录弹窗"后 `LayoutInflater.inflate` 加载布局，`AlertDialog.Builder.setView(dialogView)` 后 `create().show()`。
- 按钮在对话框显示后通过 `dialogView.findViewById` 取到并绑定监听：`Sign in` 用 Toast 回显账号密码后关闭，`Cancel` 直接关闭。

```java
View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_login, null);
AlertDialog loginDialog = new AlertDialog.Builder(this).setView(dialogView).create();
btnSignIn.setOnClickListener(v -> { /* 回显后 dismiss */ });
btnCancel.setOnClickListener(v -> loginDialog.dismiss());
loginDialog.show();
```

**运行结果**

实验二所在页面同时作为实验导航页，可进入其余四个实验：

![实验二 页面与导航](docs/screenshots/exp2_page.png)

点击"打开登录弹窗"后的自定义对话框，橙色标题条、两个输入框与两个按钮与指导书示例一致：

![实验二 自定义对话框](docs/screenshots/exp2_dialog.png)

### 4.3 实验三：使用 XML 定义菜单

**要求**：字体大小有"小 / 中 / 大"三个选项，分别对应 10、16、20 号字，点击后设置测试文本字号；另有一个普通菜单项，点击后弹 Toast；字体颜色有"红色 / 黑色"两个选项，点击后设置测试文本字体颜色。

**实现要点**

- `res/menu/main_menu.xml` 用嵌套 `<menu>` 定义两级菜单：「字体大小」子菜单（小 10 号 / 中 16 号 / 大 20 号）、普通菜单项、「字体颜色」子菜单（红色 / 黑色）。
- `MenuActivity.onCreateOptionsMenu` 中 `getMenuInflater().inflate(R.menu.main_menu, menu)`；`onOptionsItemSelected` 中按 `item.getItemId()` 分支处理，字号用 `tvTest.setTextSize(10/16/20)`（单位为 sp），颜色用 `setTextColor(Color.RED/BLACK)`。

```xml
<item android:title="字体大小">
    <menu>
        <item android:id="@+id/size_small" android:title="小(10号)"/>
        <item android:id="@+id/size_mid"   android:title="中(16号)"/>
        <item android:id="@+id/size_big"   android:title="大(20号)"/>
    </menu>
</item>
<item android:id="@+id/item_normal" android:title="普通菜单项"/>
<item android:title="字体颜色">
    <menu>
        <item android:id="@+id/color_red"   android:title="红色"/>
        <item android:id="@+id/color_black" android:title="黑色"/>
    </menu>
</item>
```

**运行结果**

点击 ActionBar 右侧"⋮"展开选项菜单，可见三个一级项，两个带子菜单箭头：

![实验三 选项菜单](docs/screenshots/exp3_menu.png)

展开「字体大小」子菜单，三档字号与要求一致：

![实验三 字体大小子菜单](docs/screenshots/exp3_submenu.png)

点击「普通菜单项」弹出 Toast：

![实验三 普通菜单项 Toast](docs/screenshots/exp3_toast.png)

依次选择「大(20号)」与「红色」后，测试文本变为 20sp 红色，字号与颜色同时生效：

![实验三 设置结果](docs/screenshots/exp3_result.png)

### 4.4 实验四：上下文操作模式（ActionMode）的上下文菜单

**要求**：使用 `ListView` 或 `ListActivity` 创建列表；为 List Item 创建 ActionMode 形式的上下文菜单。

**实现要点**

- `ListActivity` 用 `ArrayAdapter` + 自定义 `item_list.xml` 展示 8 条数据。
- 长按任意条目触发 `startActionMode(callback)`，`onCreateActionMode` 中 `inflate` 菜单 `action_menu.xml`（含"删除"项，图标为垃圾桶）；标题随选中数量更新为 `1 selected`、`2 selected`。
- 选中状态自己维护 `Set<Integer> selectedPos`，并继承 `ArrayAdapter` 重写 `getView`，给选中的行设置浅蓝背景 `#66CCFF`，解决"选中了但看不出来"的问题。
- 点击动画条上的"删除"：把选中下标倒序排序后依次 `remove`，避免删除时下标错位；删除完成 `mode.finish()`，退出 ActionMode 时清空选中集合并刷新。
- 关键代码：

```java
listView.setOnItemLongClickListener((parent, view, position, id) -> {
    if (actionMode == null) actionMode = startActionMode(callback);
    selectItem(position);
    return true;
});

// 删除：从大到小，防止下标错乱
ArrayList<Integer> sortPos = new ArrayList<>(selectedPos);
sortPos.sort((a, b) -> b - a);
for (int p : sortPos) dataList.remove(p);
```

**运行结果**

长按进入 ActionMode，选中两条后标题显示"2 selected"，选中行整行浅蓝高亮，右上角为删除图标：

![实验四 ActionMode 多选](docs/screenshots/exp4_actionmode.png)

点击删除后，被选中的"列表数据 2""列表数据 3"消失，其余条目顺序正确、无错位：

![实验四 删除结果](docs/screenshots/exp4_deleted.png)

### 4.5 实验五：使用 RecyclerView 实现列表视图

**要求**：使用原动物图片资源，列表项包含图片、名称（沿用实验一）；使用 `RecyclerView`、`Adapter` 与 `ViewHolder` 展示数据；单击显示名称，增加一条记录后列表立即更新；验证滚动正常、点击对象正确、更新后无错位。

**实现要点**

- 数据实体 `Animal`（name + 图片资源 id），初始数据为实验一的 6 种动物。
- `AnimalRecyclerAdapter extends RecyclerView.Adapter<AnimalViewHolder>`：`onCreateViewHolder` 加载 `item_recycler_animal.xml`，`onBindViewHolder` 绑定名称与图片，`ViewHolder` 持有 `TextView` 与 `ImageView` 引用，避免重复 `findViewById`。
- 点击事件通过自定义接口 `OnItemClickListener` 回调到 Activity，用 `getBindingAdapterPosition()` 取位置并判 `NO_POSITION`，防止复用导致的点击错位。
- 新增记录时只调用 `notifyItemInserted(size - 1)` 局部刷新，并 `scrollToPosition` 滚到新条目，不整表重绘。

```java
btnAdd.setOnClickListener(v -> {
    int idx = random.nextInt(names.length);
    animalData.add(new Animal(names[idx], imgIds[idx]));
    adapter.notifyItemInserted(animalData.size() - 1);
    recyclerView.scrollToPosition(animalData.size() - 1);
});
```

**运行结果**

初始 6 条动物记录，图片 + 名称的列表项复用了实验一的图片资源：

![实验五 初始列表](docs/screenshots/exp5_list.png)

连续点击两次"新增动物记录"后，列表增加到 8 条并自动滚动到新记录，原有条目位置与图片没有错乱：

![实验五 新增记录](docs/screenshots/exp5_added.png)

点击任意条目，Toast 正确显示被点中的动物名称（此处点的是新增的 Cat，提示"选中：Cat"，说明 reclaimed/复用的条目点击对象正确）：

![实验五 点击提示](docs/screenshots/exp5_click.png)

## 五、开发中遇到的问题与解决

| 问题 | 现象 | 解决办法 |
| --- | --- | --- |
| Android 13+ 通知不显示 | 点击列表项无任何通知 | `AndroidManifest.xml` 声明 `POST_NOTIFICATIONS` 权限，运行时用 `ActivityCompat.requestPermissions` 申请；发送处捕获 `SecurityException` 兜底 |
| 通知图标显示为白色方块 | 通知小图标只有一个白色剪影 | `setSmallIcon` 改用 `ic_launcher_foreground`，同时 `setLargeIcon` 设置应用启动图标位图，通知栏可见应用图标 |
| 通知互相覆盖 | 连续点多个动物只剩最后一条 | 通知 id 由固定值 1 改为 `notifyId++` 自增 |
| Android 15+ 内容被状态栏遮挡 | 首行列表项被状态栏压住、底部按钮压到导航条 | targetSdk 35 起强制 edge-to-edge，新增 `SystemBarInsets` 工具类，在窗口 attach 后取根窗口 `WindowInsets` 给内容视图补 padding |
| ActionMode 选中项无视觉反馈 | 只有标题数字变化，看不出选了哪几行 | 自定义 `ArrayAdapter` 重写 `getView`，按选中集合设置行背景色 |
| ActionMode 弹出后列表下移 | 再次点击坐标偏到别的行 | 这是上下文操作条占用空间导致的正常布局变化，交互上按点击的实际行处理即可 |
| RecyclerView 点击错位风险 | 复用后可能点到错误对象 | 使用 `getBindingAdapterPosition()` 并判 `NO_POSITION`，越界直接返回 |
| 新增记录后列表错乱 | 整表 `notifyDataSetChanged` 会丢失动画且易错位 | 改为 `notifyItemInserted` 局部刷新 |

## 六、与任务书要求的对照

| 实验 | 任务书要求 | 完成情况 |
| --- | --- | --- |
| 一 | 用 SimpleAdapter 实现带图列表 | 已完成 |
| 一 | 注意列表项布局（名称左、图片右） | 已完成 |
| 一 | 图片使用附件资源 | 已完成（6 张动物图片放入 drawable） |
| 一 | Toast 显示选中的列表项信息 | 已完成 |
| 一 | 点击发送通知，图标为应用图标、标题为列表项内容 | 已完成 |
| 二 | 自建布局并用 `setView()` 加入对话框 | 已完成（含橙色 ANDROID APP 标题条） |
| 三 | XML 定义菜单，字号 10/16/20 三档 | 已完成 |
| 三 | 普通菜单项点击弹 Toast | 已完成 |
| 三 | 字体颜色红/黑两项 | 已完成 |
| 四 | ListView/ListActivity 创建列表 | 已完成 |
| 四 | 为 List Item 创建 ActionMode 上下文菜单 | 已完成（多选 + 删除） |
| 五 | 复用动物图片与名称 | 已完成 |
| 五 | RecyclerView + Adapter + ViewHolder | 已完成 |
| 五 | 单击显示名称、新增后立即更新 | 已完成 |
| 五 | 滚动正常、点击正确、更新不错位 | 已验证（见 4.5 三张截图） |

## 七、实验总结

本次实验用一个工程覆盖了 Android 界面开发中最常用的几类组件：列表（`ListView` / `RecyclerView`）、对话框（`AlertDialog` 自定义布局）、菜单（XML 选项菜单与 ActionMode 上下文菜单）。

收获主要有三点：一是理解了"数据 → Adapter → View"这条主线，`SimpleAdapter` 与 `RecyclerView.Adapter` 只是这条主线上的两种不同实现；二是理解了 `ViewHolder` 复用带来的性能收益，以及它给点击定位带来的坑（必须用 `getBindingAdapterPosition`）；三是踩到了版本适配的坑——通知权限、通知图标、edge-to-edge 强制全屏等，都是 Android 13/15 之后才出现的问题，排查过程中也学会了用 `adb`、`uiautomator dump`、`logcat` 定位界面与运行时问题。



---

## 附：编译与运行

```bash
# 命令行编译（Windows）
gradlew.bat assembleDebug

# 产物位置
app/build/outputs/apk/debug/app-debug.apk

# 安装到设备
adb install -r app/build/outputs/apk/debug/app-debug.apk
```


