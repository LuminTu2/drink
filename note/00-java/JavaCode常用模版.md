## 01📝Java 中初始化 List 集合的 N 种方式



<img src="https://gitee.com/LuminKu/picture/raw/master/pictures/20260103195121995.png" alt="1764917865095" style="zoom:50%;" />



> 参考文献: [Java 中初始化 List 集合的 6 种方式! - Java技术栈 - 博客园](https://www.cnblogs.com/javastack/p/10074847.html)

 ### 1. 常规方式new

```java
List<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("orange");
System.out.println(fruits);
```

> ​	这种就是我们平常用的最多最平常的方式了，不做过多说明，后面缺失的泛型类型在 JDK 7 之后就可以不用写具体的类型了，改进后会自动推断类型。

### 2. Arrays工具类

```java
// 生成的list的容量不可变，add(x) 会报错
List<String> cmd = Arrays.asList("ping", "8.8.8.8");
cmd.forEach(x -> System.out.print(x + " "));
```



注意，上面的 asList 是 Arrays 的静态方法，这里使用了静态导入。这种方式添加的是不可变的 List, 即不能添加、删除等操作，需要警惕。

> `import static java.util.Arrays.asList;`

若需要可变的List，则需用 ArrayList 包装一下

```java
// 若需要可变的List，则需用 ArrayList 包装一下
cmd = new ArrayList<>(cmd);
cmd.add("-n");
cmd.add("-4");
cmd.forEach(x -> System.out.print(x + " "));
```

```plain
ping 8.8.8.8 -n 4 
```

### 3. Collections 工具类

```java
List<String> peaches = Collections.nCopies(2, "peach");
System.out.println(peaches);
```

这种方式添加的是不可变的`final int n;`、复制某个元素N遍的工具类，以上程序输出：

```plain
[apple, apple, apple]
```

还有初始化单个对象的 List 工具类，这种方式也是不可变的，集合内只能有一个元素，这种也用得很少啊。

```java
List<String> wildGoose = Collections.singletonList("wild goose");
System.out.println(wildGoose);
```

还有一个创建空 List 的工具类，没有默认容量，节省空间，但不知道实际工作中有什么鸟用，返回空集合给前端，且该空集合是单例，核心代码`public static final List EMPTY_LIST = new EmptyList<>();`。

```java
List<String> empty = Collections.emptyList();
```

### 4、匿名内部类

```java
List<String> studs = new ArrayList<>(){
    {
        add("LuminKu");
        add("Jerry");
        add("Tom");
    }
};
System.out.println(studs);
```



```err
java: 无法推断java.util.ArrayList<E>的类型参数
  原因: -source 8 中不支持 '<>' 具有匿名的内部类
    (请使用 -source 9 或更高版本以启用 '<>' 具有匿名的内部类)
```

这种使用了匿名内部类的方式，一气喝成，是不是很高大上？栈长我曾经也使用过这种方式，不过我觉得这种看似高级，实现也没什么卵用。

### 5、JDK8 Stream

Stream 是 JDK 8 推出来的新概念，比集合还要更强大，还可以和集合互相转换。

1. Stream.of(T... values) 构造器

> ```java
> public static<T> Stream<T> of(T... values);
> ```

```java
List<String> colors = Stream.of("red", "green", "blue")
    .collect(Collectors.toList());
System.out.println(colors);
```

2. Stream.generate(s)生成器

> ```java
> public static<T> Stream<T> generate(Supplier<? extends T> s);
> ```

```java
List<Integer> randomNumbers = Stream
        .generate(()-> new Random().nextInt(10)) // 生成随机数
        .limit(5)               // 限制生成 5 个随机数
        .collect(Collectors.toList());  // 收集到列表中
System.out.println(randomNumbers);
// [1, 2, 1, 5, 2]
```

3. Stream.iterate(seed, f)迭代器

> ```java
> public static<T> Stream<T> iterate(final T seed, final UnaryOperator<T> f);
> ```

```java
List<Integer> orders = Stream.iterate(1, x -> 1 + x)
        .limit(5)
        .collect(Collectors.toList());
System.out.println(orders);
// [1, 2, 3, 4, 5]

List<Integer> opposite = Stream.iterate(1, x -> x + 1)
    .map(x -> -x)
    .limit(5)
    .collect(Collectors.toList());
// [-1, -2, -3, -4, -5]
```

### 6、JDK9 List.of

JDK 9 里面新增的 List 接口里面的静态方法，同样也是不可变的。

```java
List<String> phones = List.of("RedMi", "XiaoMi", "IPhone", "HuaWei");
System.out.println(phones);
```

另外，Map, Set 也有类似的初始化的方法，大家有兴趣的可以试一下。

