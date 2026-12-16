# NewSBB-6

스프링부트 글·댓글 REST API 에 회원을 더하고, 요청자를 인증(username·password 파라미터 → apiKey 파라미터 → 로그인으로 받은 apiKey 를 `Authorization` 헤더 또는 HttpOnly 쿠키로 → JWT 액세스 토큰 우선 → 스프링 시큐리티 필터·인가 → 시큐리티 컨텍스트·CORS)하고 글·댓글의 수정·삭제 권한을 확인하는 과정을 테스트를 먼저 쓰는 TDD 로 작은 단계마다 커밋하며 만드는 저장소.

- 참고 : [강의 설명 1\~132강](https://www.slog.gg/p/14181), 강사 저장소 [jhs512/p-14181-2](https://github.com/jhs512/p-14181-2) (커밋 `001~132`)
- 진행 방식
  - 강사 저장소의 커밋 순서를 따르되, 기능이 바뀌는 단계는 테스트를 먼저 커밋(실패)하고 구현을 커밋(통과)한다.
  - 커밋이 있는 강의만 단계 번호를 매긴다. 설명만 있는 강의(3, 8, 12, 13, 16, 17, 21, 22, 24, 26, 34, 41\~47, 50, 56, 58, 60\~63, 67, 76\~80, 82, 83, 95, 98\~103, 106, 109, 113, 116, 117, 124강)는 단계로 만들지 않는다.
- 단계 번호 : 세 자리 번호 001, 002 ... / 한 강의 안의 커밋은 하위 번호 `-1`, `-2` ...
  - 제목 끝의 `(실패)` 는 테스트가 실패하는 상태로 커밋했다는 뜻이다.
- 진행 기록·결정 사항 : [NewSBB-6.txt](NewSBB-6.txt)

## 개발 환경

| 항목 | 버전 |
|---|---|
| JDK | 25 (Temurin 25.0.5) |
| Spring Boot | 4.2.0 |
| Gradle | 9.8.2 (Kotlin DSL) |
| DB | H2 (dev : 파일 `./db_dev`, test : 메모리) |
| API 문서 | springdoc-openapi 3.2.0 |
| 테스트 | JUnit 5, MockMvc |

## 실행 방법

- 실행 : `./gradlew bootRun` 후 `http://localhost:8080` (API 문서 : `/swagger-ui/index.html`)
- 테스트 : `./gradlew test`

## 개발 일지

각 단계는 다음 형식으로 적는다.

- **링크** : 단어 "링크"를 누르면 해당 커밋 페이지로 이동해 직전 단계와의 코드 변경(diff)을 볼 수 있다
- **원인** : 이 단계가 필요한 이유 (발견한 문제나 개선점)
- **작업** : 추가·수정·삭제한 기능, 클래스, 메서드, 파일
- **설명** : 작업의 구현 방식과 동작 원리 (작업에 적은 내용은 반복하지 않는다)

### 001 프로젝트 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7d2e0ac41a0122a4f4da6eb7585e9fe1c98eb476)**
- **원인** : 아무것도 없는 저장소에서 시작하므로 실행할 수 있는 스프링부트 프로젝트가 필요하다.
- **작업**
  - 추가 : Spring Initializr 뼈대 — `build.gradle.kts`(Spring Boot 4.2.0, Java 25, Spring Web MVC, Lombok, DevTools), `settings.gradle.kts`, Gradle Wrapper 9.8.2
  - 추가 : `BackApplication`, `BackApplicationTests`(`contextLoads`), `application.yaml`
  - 추가 : `.gitignore`, `.gitattributes`, `README.md`, `NewSBB-6.txt`
- **설명**
  - 강사 저장소 001 커밋과 같은 내용이다. 단, 강사 커밋에 함께 들어간 로컬 DB 파일 `db_dev.mv.db` 는 넣지 않았다. (강사 저장소는 002 에서 이 파일을 지운다)
  - `.gitattributes` 로 `gradlew` 는 LF, `*.bat` 는 CRLF, `*.jar` 는 바이너리로 고정해 Windows 에서도 줄바꿈이 섞이지 않게 한다.

### 002 기반 프로젝트 글·댓글 API 가져오기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ef3d2451bb38bc5abb3b6d129d7cdf15e8ad498c)**
- **원인** : 인증을 붙일 대상인 글·댓글 API 가 없다. 강의는 이전 강의(스프링부트, REST API)의 결과물을 그대로 가져와 시작한다.
- **작업**
  - 추가 : 글 API `ApiV1PostController`(`/api/v1/posts` 다건·단건 조회, 작성, 수정, 삭제), 댓글 API `ApiV1PostCommentController`(`/api/v1/posts/{postId}/comments`)
  - 추가 : `Post`, `PostComment`, `PostDto`, `PostCommentDto`, `PostRepository`, `PostService`
  - 추가 : `BaseEntity`, `RsData`, `ResponseAspect`, `GlobalExceptionHandler`, `BaseInitData`(샘플 글 3개·댓글 5개), `SpringDocConfig`, `WebMvcConfig`(CORS), `HomeController`
  - 추가 : `application-dev.yaml`(파일 H2), `application-test.yaml`(메모리 H2), 글·댓글 컨트롤러 테스트
  - 수정 : `build.gradle.kts` — JPA, Validation, H2, H2 콘솔, springdoc 의존성 추가, description `NewSBB`, 들여쓰기를 탭으로
  - 수정 : `BackApplication` 에 `@EnableJpaAuditing`, `application.yaml` 에 dev 프로필·JPA·로그 설정, `.gitignore` 에 로컬 DB 파일
  - 삭제 : `BackApplicationTests`
- **설명**
  - 강사 저장소 002 커밋과 같은 트리다. 강사는 기반 프로젝트 [jhs512/p-14172-2](https://github.com/jhs512/p-14172-2) 의 태그 `068` 을 임시 브랜치에 병합한 뒤 `--squash` 로 한 커밋으로 합쳤다. 이 저장소는 그 결과 트리를 그대로 가져왔고, description 만 `NewSBB` 로 바꿨다.
  - Gradle Wrapper 는 001 의 것(9.8.2)을 유지한다.
  - 응답은 `RsData(resultCode, msg, data)` 로 감싸고, `ResponseAspect` 가 `resultCode` 앞자리(`201-1` → 201)를 HTTP 상태 코드로 설정한다.
  - 테스트는 `test` 프로필(메모리 DB)에서 `@SpringBootTest` + `MockMvc` 로 돌고, `@Transactional` 로 테스트마다 롤백된다. 글 9개, 댓글 5개 테스트가 통과한다.

### 003 회원 엔티티와 샘플 회원 5명

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a63ae64844cb6facf6e2f1710be7b173b1d9ed7b)**
- **원인** : 인증은 "요청한 사람이 누구인지" 확인하는 일이다. 로그인하려면 회원가입으로 회원 정보가 먼저 등록돼 있어야 하고, 그러려면 회원 테이블이 있어야 한다.
- **작업**
  - 추가 : `Member` 엔티티(`username`, `password`, `nickname`), `MemberRepository`, `MemberService`(`count`, `join`)
  - 수정 : `BaseInitData`
    - 이전 : `work1()` 에서 샘플 글·댓글 생성
    - 이후 : `work1()` 샘플 회원 5명(system, admin, user1, user2, user3, 비밀번호 1234) / `work2()` 샘플 글·댓글 / `work3()` 빈 메서드
- **설명**
  - 강사 저장소 004 커밋(4강)과 같다. 회원이 생기기만 하고 API 응답은 바뀌지 않으므로 테스트 없이 한 커밋으로 둔다.
  - 회원 id 는 생성 순서대로 system 1, admin 2, user1 3, user2 4, user3 5 이다.
  - 샘플 데이터는 회원 → 글 순으로 만든다. 다음 단계에서 글·댓글 작성자로 회원을 쓰기 때문이다.
  - 아직 username 중복 검사가 없고 비밀번호도 평문으로 저장한다. (강의에서 뒤에 다룬다)

### 004-1 글·댓글 작성자 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afcbd6407d247d85bd617116a22a055e792a8893)**
- **원인** : 회원이 생겼지만 글·댓글은 누가 썼는지 모른다. 작성 API 로 만든 글·댓글에 작성자가 들어가야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`ApiV1PostControllerTest.t1`) — 작성된 글의 작성자 username 이 `user1` 인지 검사
  - 수정 : 댓글 작성 테스트(`ApiV1PostCommentControllerTest.t5`) — 작성된 댓글의 작성자 username 이 `user1` 인지 검사
- **설명**
  - 실패 이유 : `Post`, `PostComment` 에 `getAuthor()` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강의 5강은 인증 전이라 컨트롤러가 작성자를 `user1` 로 고정한다. 그래서 테스트도 `user1` 을 기대한다.
  - 작성자는 아직 응답(DTO)에 없으므로 응답이 아니라 저장된 엔티티를 서비스로 다시 읽어 검사한다.

### 004-2 글·댓글 작성자 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f9561322bc414c63c5e92997a9b68bdc29916cfd)**
- **원인** : 004-1 테스트가 글·댓글의 작성자를 요구하지만 엔티티에 작성자 필드가 없다.
- **작업**
  - 추가 : `Post.author`, `PostComment.author` — `@ManyToOne(fetch = LAZY) Member`
  - 추가 : `MemberRepository.findByUsername`, `MemberService.findByUsername`
  - 수정 : 작성자를 받도록 생성 메서드 변경
    - 이전 : `new Post(title, content)`, `post.addComment(content)`, `postService.write(title, content)`, `postService.writeComment(post, content)`
    - 이후 : `new Post(author, title, content)`, `post.addComment(author, content)`, `postService.write(author, title, content)`, `postService.writeComment(author, post, content)`
  - 수정 : 글·댓글 작성 컨트롤러 — `memberService.findByUsername("user1")` 로 찾은 회원을 작성자로 지정
  - 수정 : `BaseInitData.work2()` — 샘플 글·댓글에 작성자 지정 (글 1·2 user1, 글 3 user2, 댓글 1-1·1-2 user1, 1-3 user2, 2-1·2-2 user3)
- **설명**
  - 강사 저장소 005 커밋(5강)과 같다. 004-1 테스트가 통과한다.
  - 아직 요청자를 알 방법이 없어서 컨트롤러는 작성자를 임시로 `user1` 로 고정한다. 다음 단계들에서 요청자를 확인하는 방법을 차례로 바꾼다.
  - 작성자 연관관계는 처음부터 `LAZY` 로 둔다. 글·댓글을 읽을 때마다 회원까지 함께 조회하지 않고, 작성자를 실제로 쓸 때 조회한다.

### 005-1 글 응답 작성자 정보 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afe04afe1b381f34eba7ea6a93d4566283d923fe)**
- **원인** : 작성자가 저장되지만 글 응답에는 작성자가 없어 API 를 쓰는 쪽(프론트엔드)이 누가 쓴 글인지 알 수 없다. 응답 스펙이 바뀌므로 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 작성·단건조회·다건조회 테스트(`t1`, `t4`, `t5`) — 응답의 `authorId`, `authorName` 이 작성자의 id·이름과 같은지 검사
- **설명**
  - 실패 이유 : 작성자 이름을 돌려줄 `Member.getName()` 이 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소에서는 응답을 먼저 바꾸고(6강, 006) 테스트를 나중에 고친다(7강, 007). 이 저장소는 007 의 글 테스트 부분을 먼저 커밋한다.
  - 작성자 엔티티를 통째로 넣지 않고 id 와 이름만 넣는다. DTO 에는 꼭 필요한 데이터만 담는다(최소 공개 원칙, 8강). 회원을 통째로 내보내면 비밀번호 같은 정보까지 나갈 수 있다.

### 005-2 글 응답에 작성자 번호·이름 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/178c4bd034949342eb073fec4c0f2f42273ae50f)**
- **원인** : 005-1 테스트가 글 응답에 `authorId`, `authorName` 을 요구한다.
- **작업**
  - 추가 : `Member.getName()` — `nickname` 을 돌려준다
  - 수정 : `PostDto`
    - 이전 : `id, createDate, modifyDate, title, content`
    - 이후 : `id, createDate, modifyDate, authorId, authorName, title, content`
- **설명**
  - 강사 저장소 006 커밋(6강)과 같다. 005-1 테스트가 통과한다.
  - 응답에서는 `nickname` 대신 `name` 이라는 이름을 쓴다. `getName()` 이 실제로 어떤 필드를 돌려줄지는 회원 엔티티 안에서만 정하면 된다.
  - 작성자가 `LAZY` 라서 DTO 를 만들 때 `post.getAuthor().getName()` 을 호출하는 순간 회원을 조회한다. 컨트롤러 메서드가 `@Transactional` 이라 이 시점에 조회할 수 있다.
  - 실행 확인 : `GET /api/v1/posts/3` → `"authorId":4,"authorName":"유저2"`

### 005-3 댓글 응답 작성자·글 번호 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8e5a1737f51da844af7b2fb11149eededbe4e639)**
- **원인** : 댓글 응답에도 작성자가 없고, 댓글만 따로 받았을 때 어느 글의 댓글인지도 알 수 없다. 응답 스펙을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 댓글 단건조회·다건조회·작성 테스트(`t1`, `t2`, `t5`) — 응답의 `authorId`, `authorName`, `postId` 검사
- **설명**
  - 실패 이유 : 컴파일은 되지만 댓글 응답에 해당 필드가 없어 세 테스트가 `No value at JSON path "$.authorId"` 로 실패한다.
  - 강사 저장소 007 커밋(7강)의 댓글 테스트 부분이다.
  - 글도 id 만 넣는다(`postId`). 글 제목·내용까지 넣으면 댓글 응답이 커지고, 필요하면 글 API 로 따로 조회하면 된다(8강).

### 005-4 댓글 응답에 작성자 번호·이름과 글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d5a67e1d43371bec9cfaa2eb97671a79c2d14910)**
- **원인** : 005-3 테스트가 댓글 응답에 `authorId`, `authorName`, `postId` 를 요구한다.
- **작업**
  - 수정 : `PostCommentDto`
    - 이전 : `id, createDate, modifyDate, content`
    - 이후 : `id, createDate, modifyDate, authorId, authorName, postId, content`
- **설명**
  - 강사 저장소 006-2 커밋(6강)과 같다. 005-3 테스트가 통과한다.
  - 실행 확인 : `GET /api/v1/posts/2/comments/4` → `"authorId":5,"authorName":"유저3","postId":2` (8강의 "적당한 DTO 결과" 예시와 같은 모양)

### 006-1 글 작성 username 파라미터 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/81f63c80cc0ec801f6257ffd8eef4be9d4de5a87)**
- **원인** : 글 작성자가 `user1` 로 고정돼 있어 누가 요청해도 user1 의 글이 된다. 요청에 "나는 누구다"라는 정보(신분증)를 담아 보내게 해야 한다. 먼저 username 파라미터로 작성자를 정하는 테스트를 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`t1`)
    - 이전 : `POST /api/v1/posts`, 작성자 `user1` 기대
    - 이후 : `POST /api/v1/posts?username=user2`, 작성자 `user2` 기대
- **설명**
  - 실패 이유 : 컨트롤러가 아직 `username` 파라미터를 받지 않고 작성자를 user1 로 고정하므로 `expected: "user2" but was: "user1"` 로 실패한다.
  - 강사 저장소 009 커밋(9강)의 테스트는 `username=user1` 을 쓴다. 고정 작성자와 같은 user1 이면 구현 전에도 통과하므로 user2 로 바꿔 파라미터가 실제로 쓰이는지 확인한다.

### 006-2 글 작성 username 파라미터로 작성자 지정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bc92e45e510aa8c4543b5e4db1ab3ffe136d2194)**
- **원인** : 006-1 테스트가 `username` 파라미터로 작성자를 정하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody)` — 작성자 `user1` 고정
    - 이후 : `write(reqBody, @NotBlank @Size(min = 2, max = 30) String username)` — `memberService.findByUsername(username)` 으로 작성자 지정
  - 추가 : `ApiV1PostController` 에 `@Validated`
- **설명**
  - 강사 저장소 009 커밋(9강)과 같다. 006-1 테스트가 통과한다.
  - `@RequestParam` 을 붙이지 않은 단순 타입 매개변수는 같은 이름의 요청 파라미터(`?username=`)로 채워지고, 없으면 `null` 이다.
  - 매개변수에 붙인 `@NotBlank`, `@Size` 는 클래스에 `@Validated` 가 있어야 검사된다. 메서드를 부르기 전에 검사하고, 어기면 `ConstraintViolationException` 을 던진다.
  - 실행 확인 : `?username=user2` 로 작성하면 `"authorId":4,"authorName":"유저2"`. `username` 없이 보내면 `ConstraintViolationException` 을 처리하는 곳이 없어 500 이 나온다. (006-3, 006-4 에서 다룬다)
  - 문제 : 다른 사람의 username 만 알면 그 사람인 척(사칭) 글을 쓸 수 있다.

### 006-3 username 누락 응답 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0a88d62df5d9528a5c2fa50a8bece44e7b438e58)**
- **원인** : `username` 없이 글을 쓰면 파라미터 검사에서 `ConstraintViolationException` 이 나지만, 처리하는 곳이 없어 500 이 나간다. 본문 검사 실패(`400-1`)와 같은 형식의 응답을 테스트로 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t10`("글 작성, without username") — 400, `400-1`, `username-NotBlank-must not be blank` 기대
- **설명**
  - 실패 이유 : 예외가 처리되지 않고 그대로 올라와 `ServletException: ... ConstraintViolationException: write.username: must not be blank` 로 실패한다.
  - 강사 저장소 009-2 커밋(9강)에는 테스트가 없다. 이 저장소는 그 커밋이 고치는 동작을 이 테스트로 확인한다.
  - 메시지 형식은 본문 검사 실패와 같게 `필드-검사이름-기본메시지` 이다. (예: `title-NotBlank-must not be blank`)

### 006-4 파라미터 검증 실패 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3957047a993053c745f382c232b614b7eafdb8bb)**
- **원인** : 006-3 테스트가 파라미터 검사 실패를 400 응답으로 바꾸라고 요구한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(ConstraintViolationException)` — 400, `400-1`, 위반 내용을 `필드-검사이름-메시지` 로 정렬해 줄바꿈으로 연결
- **설명**
  - 강사 저장소 009-2 커밋(9강)과 같다. 006-3 테스트가 통과한다.
  - 필드 이름은 위반 경로 `write.username` 에서 메서드 이름 뒤 부분(`username`)을 쓴다.
  - 검사 이름은 메시지 템플릿 `{jakarta.validation.constraints.NotBlank.message}` 를 `.` 으로 나눈 뒤 끝에서 두 번째 조각(`NotBlank`)을 쓴다.
  - 기본 메시지는 실행 환경의 언어를 따른다. 테스트에서는 `must not be blank`, 한국어 환경에서 실행하면 `공백일 수 없습니다` 가 나온다.
  - 실행 확인 : `username` 없이 작성하면 `400` / `"msg":"username-NotBlank-공백일 수 없습니다"`

### 007-1 틀린 비밀번호 거부 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b5f81304dfdccd80889f62d190fc3226f2530d37)**
- **원인** : username 만으로는 다른 사람인 척 글을 쓸 수 있다(사칭). 본인만 아는 비밀번호까지 받아 맞을 때만 글을 쓰게 해야 한다. 틀린 비밀번호를 거부하는 테스트를 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t11`("글 작성, with wrong password") — 틀린 비밀번호로 요청하면 "비밀번호가 일치하지 않습니다." 예외로 요청이 실패해야 한다
  - 수정 : 글 작성 테스트(`t1`) — `?username=user2&password=1234`
  - 수정 : username 누락 테스트(`t10`) — `?password=1234` 를 붙여 username 만 빠진 경우를 검사
- **설명**
  - 실패 이유 : 아직 비밀번호를 검사하지 않아 글이 그대로 작성되므로 `Expecting code to raise a throwable` 로 실패한다.
  - 강사 저장소 010 커밋(10강)은 틀린 비밀번호에 `IllegalArgumentException` 을 던질 뿐 응답으로 바꾸지 않는다(500). 그래서 이 단계의 테스트는 응답이 아니라 `mvc.perform` 이 예외로 끝나는지를 검사한다. 응답 형식은 008 에서 다룬다.
  - `t10` 에 비밀번호를 붙인 이유 : 다음 단계에서 `password` 도 필수 파라미터가 되면 둘 다 빠진 요청은 두 줄 메시지가 된다. 이 테스트는 username 누락만 보도록 범위를 좁힌다.

### 007-2 비밀번호 파라미터로 사칭 방지

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9348e3eac6ab1aad5c5218e3d59daa6a334ef03e)**
- **원인** : 007-1 테스트가 틀린 비밀번호로 쓴 글을 거부하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody, username)`
    - 이후 : `write(reqBody, username, @NotBlank @Size(min = 2, max = 30) String password)` — 회원의 비밀번호와 다르면 `IllegalArgumentException("비밀번호가 일치하지 않습니다.")`
- **설명**
  - 강사 저장소 010 커밋(10강)과 같다. 007-1 테스트가 통과한다.
  - 해결된 것 : 다른 사람의 비밀번호를 모르면 그 사람인 척 글을 쓸 수 없다.
  - 실행 확인 (남은 문제 — 오류 응답이 통일되지 않는다)
    - 맞는 비밀번호 → `201` / `201-1`
    - 틀린 비밀번호 → `500` (스프링 기본 오류 응답, `RsData` 형식이 아님)
    - 없는 회원 → `404` / `404-1` "해당 데이터가 존재하지 않습니다." (`Optional.get()` 의 `NoSuchElementException`)
  - 그 밖에 남은 문제 : 요청마다 username·password 를 보내야 하고, 클라이언트가 그것을 저장해 둬야 한다.

### 008-1 인증 실패 401 응답 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ab1ab5e94a2cc2a15aa22030fd872970c43c8298)**
- **원인** : 인증에 실패했을 때 응답이 경우마다 다르다. 틀린 비밀번호는 500(스프링 기본 오류), 없는 회원은 404 `404-1` 이다. 둘 다 "인증 실패"이므로 같은 형식(`RsData`)과 401 상태 코드로 응답하게 테스트를 먼저 적는다.
- **작업**
  - 수정 : 틀린 비밀번호 테스트(`t11`)
    - 이전 : 예외로 요청이 실패하는지 검사
    - 이후 : 401, `401-2`, "비밀번호가 일치하지 않습니다." 응답 검사
  - 추가 : 없는 회원 테스트 `t12`("글 작성, with wrong username") — 401, `401-1`, "존재하지 않는 회원입니다." 응답 검사
- **설명**
  - 실패 이유 : `t11` 은 `IllegalArgumentException` 이 처리되지 않아 `ServletException` 으로, `t12` 는 `Status expected:<401> but was:<404>` 로 실패한다.
  - 기대하는 `resultCode`·메시지는 강사 저장소 011 커밋(11강)의 값이다. 이 테스트는 11강의 세 커밋(008-2~008-4)이 모두 들어가야 통과한다.

### 008-2 resultCode 를 담는 서비스 예외 도입 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/23aa056c4ea93295a2148ffda6341b39aff13dd9)**
- **원인** : 인증 실패를 같은 형식으로 응답하려면, 예외가 `resultCode` 와 메시지를 함께 실어 날라야 한다. `IllegalArgumentException`, `NoSuchElementException` 은 메시지 하나만 담을 수 있다.
- **작업**
  - 추가 : `ServiceException(resultCode, msg)` — `getRsData()` 로 `RsData` 를 만든다
  - 수정 : `ApiV1PostController.write`
    - 이전 : 없는 회원 `findByUsername(username).get()`, 틀린 비밀번호 `IllegalArgumentException`
    - 이후 : 없는 회원 `ServiceException("401-1", "존재하지 않는 회원입니다.")`, 틀린 비밀번호 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")`
- **설명**
  - 강사 저장소 011 커밋(11강)과 같다.
  - 실패 이유 : 두 경우 모두 `ServiceException` 을 던지지만, 아직 이 예외를 응답으로 바꾸는 곳이 없어 `ServletException: ... ServiceException: 401-2 : 비밀번호가 일치하지 않습니다.` 로 실패한다.
  - `resultCode` 를 예외에 담는 이유(12강) : 실패 이유마다 코드를 달리 줄 수 있고, 그 앞자리를 HTTP 상태 코드로 쓸 수 있다.

### 008-3 서비스 예외 응답 처리 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/efae2b9ebb54f6df65e73fc1af8a0c2d41acd305)**
- **원인** : `ServiceException` 이 처리되지 않고 그대로 올라와 요청이 실패한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(ServiceException)` — `ex.getRsData()` 를 본문으로, 상태 코드는 `BAD_REQUEST` 로 응답
- **설명**
  - 강사 저장소 011-2 커밋(11강)과 같다.
  - 실패 이유 : 본문(`401-1`, `401-2` 와 메시지)은 맞게 나오지만 상태 코드를 400 으로 고정해서 `Status expected:<401> but was:<400>` 로 실패한다.
  - 정상 응답은 `ResponseAspect` 가 `resultCode` 로 상태 코드를 맞춘다. 하지만 이 애스펙트는 컨트롤러의 요청 매핑 메서드에만 걸리므로 `@ControllerAdvice` 의 예외 처리 메서드에는 적용되지 않는다.

### 008-4 서비스 예외 응답 코드를 resultCode 로 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d55d092f3cda1607ddfadc0edc6e4aed5e6e711d)**
- **원인** : 008-3 의 서비스 예외 응답이 `resultCode` 와 상관없이 400 으로 나간다.
- **작업**
  - 수정 : `GlobalExceptionHandler.handle(ServiceException)`
    - 이전 : `ResponseEntity<RsData<Void>>` 를 `BAD_REQUEST` 로 반환
    - 이후 : `HttpServletResponse` 를 받아 `response.setStatus(rsData.statusCode())` 후 `RsData<Void>` 반환
  - 수정 : `GlobalExceptionHandler` 의 `@ControllerAdvice` → `@RestControllerAdvice`
  - 수정 : README 008-3 설명 — `ResponseAspect` 가 예외 처리 메서드에 적용되지 않는 이유를 바로잡음
- **설명**
  - 강사 저장소 011-3 커밋(11강)과 같다. 008-1 테스트가 통과한다.
  - `RsData` 는 `resultCode` 앞자리로 `statusCode` 를 계산해 두므로(`401-2` → 401), 그 값으로 응답 상태를 직접 정한다. 같은 401 안에서 실패 이유는 `401-1`, `401-2` 로 구분한다.
  - `@RestControllerAdvice` 는 `@ControllerAdvice` + `@ResponseBody` 라서, `ResponseEntity` 로 감싸지 않고 돌려준 `RsData` 도 JSON 본문이 된다.
  - 실행 확인 : 틀린 비밀번호 → `401` / `401-2`, 없는 회원 → `401` / `401-1`. 두 실패가 같은 형식으로 나간다.
  - 남은 문제 : 요청마다 username·password 를 보내야 하고, 클라이언트가 그것을 저장해 둬야 한다. 개인정보가 매 요청 네트워크로 오가는 것도 좋지 않다(13강 총정리).

### 009-1 회원 apiKey 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cc036ed5856960f8c64f1d11f78cb57fcb4b68db)**
- **원인** : username·password 를 매 요청에 보내고 클라이언트에 저장해 두는 것은 보안상 좋지 않다(13강). 그 대신 쓸 인증 정보로 회원마다 고유한 apiKey 가 필요하다. 회원에게 apiKey 가 발급되는지 먼저 테스트로 적는다.
- **작업**
  - 추가 : `MemberServiceTest`
    - `t1` 샘플 회원 5명의 apiKey 가 비어 있지 않고 서로 다른지 검사
    - `t2` 새로 가입한 회원에게도 apiKey 가 발급되는지 검사
- **설명**
  - 실패 이유 : `Member.getApiKey()` 가 없어 테스트 컴파일이 실패한다. (`invalid method reference`, `cannot find symbol`)
  - 강사 저장소 014 커밋(14강)에는 테스트가 없다. apiKey 는 회원을 구분하는 신분증 역할을 하므로 회원마다 달라야 한다는 점을 테스트로 확인한다.
  - 회원 서비스만 검사하므로 `MockMvc` 없이 `@SpringBootTest` + `test` 프로필로 돌린다.

### 009-2 회원 apiKey 추가와 유니크 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2d351f401e76a37602235571da57da9b91d7f877)**
- **원인** : 009-1 테스트가 회원마다 서로 다른 apiKey 를 요구한다.
- **작업**
  - 추가 : `Member.apiKey` — `@Column(unique = true)`, 생성자에서 `UUID.randomUUID().toString()` 으로 발급
  - 수정 : `Member.username` 에 `@Column(unique = true)`
- **설명**
  - 강사 저장소 014 커밋(14강)과 같다. 009-1 테스트가 통과한다.
  - UUID 는 36자 무작위 문자열이라 사실상 겹치지 않고 추측하기도 어렵다. 그래도 같은 값이 들어가지 않도록 DB 에 유니크 제약을 건다.
  - username 도 로그인·인증에 쓰는 값이라 겹치면 안 되므로 유니크 제약을 건다. (4강에서 미룬 중복 검사의 DB 쪽 안전장치)
  - 실행 확인 : 시작 로그의 DDL 에 `api_key varchar(255)` 와 `unique (api_key)`, `unique (username)` 제약이 생긴다.
  - 주의 : 이전 단계에서 만든 `db_dev.mv.db` 가 남아 있으면 `ddl-auto: update` 가 기존 회원의 apiKey 를 비워 둔 채 컬럼만 더한다. 로컬 DB 파일을 지우고 다시 실행한다.

### 010-1 apiKey 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/005dabf0f51f11c0a41db9be787d7c58ff76656c)**
- **원인** : 회원마다 apiKey 가 생겼으니 글 작성 요청의 인증 정보를 username·password 대신 apiKey 로 바꾼다. 바뀐 요청 방식을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`t1`)
    - 이전 : `?username=user2&password=1234`
    - 이후 : user2 의 apiKey 를 서비스로 읽어 `?apiKey=<키>`
  - 수정 : 인증 정보 누락 테스트(`t10`)
    - 이전 : "without username" — `username-NotBlank-must not be blank`
    - 이후 : "without apiKey" — `apiKey-NotBlank-must not be blank`
  - 수정 : 인증 실패 테스트(`t11`)
    - 이전 : "with wrong password" — `401-2`
    - 이후 : "with wrong apiKey" — 어느 회원에게도 없는 무작위 UUID 로 요청, 401, `401-1`, "존재하지 않는 apiKey 입니다."
  - 삭제 : "with wrong username" 테스트(`t12`)
- **설명**
  - 실패 이유 : 컨트롤러가 아직 `username`, `password` 를 요구하므로 `t1`·`t11` 은 400 이, `t10` 은 `password-NotBlank-... / username-NotBlank-...` 메시지가 나와 실패한다.
  - 강사 저장소 015 커밋(15강)의 테스트는 user1 의 apiKey 를 쓰고 `t1` 만 바꾼다. 이 저장소는 고정 작성자와 구분되도록 user2 를 쓰고, 누락·실패 테스트도 apiKey 기준으로 바꾼다.
  - 틀린 apiKey 를 UUID 로 만드는 이유 : 길이 검사(30\~50자)를 통과해야 회원 조회까지 가서 `401-1` 을 확인할 수 있다.

### 010-2 apiKey 파라미터로 글 작성 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ce7642315d2880d6adca135ef6d0935aac043836)**
- **원인** : 010-1 테스트가 글 작성 시 apiKey 로 작성자를 확인하라고 요구한다.
- **작업**
  - 추가 : `MemberRepository.findByApiKey`, `MemberService.findByApiKey`
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody, username, password)` — 없는 회원 `401-1`, 틀린 비밀번호 `401-2`
    - 이후 : `write(reqBody, @NotBlank @Size(min = 30, max = 50) String apiKey)` — 없는 apiKey 면 `ServiceException("401-1", "존재하지 않는 apiKey 입니다.")`
- **설명**
  - 강사 저장소 015 커밋(15강)과 같다. 010-1 테스트를 포함해 모든 테스트(글 11개, 댓글 5개, 회원 2개)가 통과한다.
  - apiKey 하나가 "누구인지"와 "본인인지"를 함께 증명한다. 회원마다 다른 추측하기 어려운 값이라 비밀번호 비교가 따로 필요 없다.
  - 실행 확인 (user2 의 apiKey 는 H2 DB 에서 읽음)
    - user2 의 apiKey → `201` / `"authorName":"유저2"`
    - 없는 apiKey → `401` / `401-1` "존재하지 않는 apiKey 입니다."
    - apiKey 없이(예전 방식 `?username=user2&password=1234` 포함) → `400` / `apiKey-NotBlank-...`
  - 해결된 것 : 요청마다 username·password 대신 apiKey 를 보내고, 클라이언트도 apiKey 만 저장한다. apiKey 가 새도 비밀번호가 새는 것보다는 피해가 작다.
  - 남은 문제
    - apiKey 를 빼앗기면 여전히 사칭할 수 있다. 탈취가 더 어려워진 것이 아니라 피해 규모가 작아졌을 뿐이다(16강).
    - 사용자는 apiKey 를 외워 쓸 수 없다. 뒤의 강의에서 username·password 로 로그인하면 apiKey 를 받는 구조로 바꾼다(17강).

### 011-1 회원가입 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/845b7f30dbbd9f91aa11e3854059c1acb49e103e)**
- **원인** : apiKey 는 외워 쓸 수 없으므로(17강), 사용자가 username·password 로 로그인하면 apiKey 를 받는 구조가 필요하다. 로그인에 앞서 회원을 등록하는 회원가입 API 를 먼저 테스트로 적는다.
- **작업**
  - 추가 : 빈 `ApiV1MemberController`(`/api/v1/members`)
  - 추가 : `ApiV1MemberControllerTest`
    - `t1` 회원가입 — 201, `201-1`, "무명님 환영합니다. 회원가입이 완료되었습니다.", 응답 `data` 에 회원 id·날짜·이름
    - `t2` 이미 존재하는 아이디(`user1`)로 가입 — 409, `409-1`, "이미 존재하는 아이디입니다."
- **설명**
  - 실패 이유 : 컨트롤러에 가입 메서드가 없어 `POST /api/v1/members` 를 처리할 곳이 없다. `t1` 은 가입된 회원이 없어 `NoSuchElementException: No value present`, `t2` 는 요청이 정적 리소스 처리기로 넘어가 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 018 커밋(18강)과 같고, `t2` 는 참조에 없는 테스트다. 참조 018-2 의 구현이 중복 아이디를 `409-1` 로 막으므로 그 동작을 테스트로 확인한다.
  - 테스트가 `handlerType(ApiV1MemberController.class)` 를 쓰므로 컴파일되도록 빈 컨트롤러를 함께 넣는다. (참조와 같음)

### 011-2 회원가입

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9020172e8fa24bc3534f8fe11adedc3e5fff5bae)**
- **원인** : 011-1 테스트가 회원가입 API 와 중복 아이디 거부를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.join(MemberJoinReqBody)` — `POST /api/v1/members`, 요청 본문 `username`·`password`·`nickname`(각 `@NotBlank`, 2\~30자)
  - 추가 : `MemberDto(id, createDate, modifyDate, name)`
- **설명**
  - 강사 저장소 018-2 커밋(18강)과 같다. 011-1 테스트가 통과한다.
  - 가입 전에 `findByUsername` 으로 같은 아이디가 있는지 보고, 있으면 `ServiceException("409-1", ...)` 을 던진다. 409(Conflict)는 이미 있는 자원과 충돌한다는 뜻이다. 009-2 의 username 유니크 제약보다 먼저 막아 DB 오류 대신 정해진 형식으로 응답한다.
  - `MemberDto` 에는 비밀번호·apiKey·username 을 넣지 않는다. 응답에는 꼭 필요한 정보만 담는다(8강).
  - 실행 확인 : 새 아이디 → `201` / "newbie님 환영합니다. 회원가입이 완료되었습니다.", `user1` 로 다시 가입 → `409` / `409-1`

### 012 아이디 중복 검사를 서비스로 이동

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bded92e75c4a7d7a2fe886604144d876726046bb)**
- **원인** : 아이디 중복 검사가 컨트롤러에 있어서, 컨트롤러를 거치지 않고 `MemberService.join` 을 부르는 곳(예: 샘플 데이터 `BaseInitData`)에서는 중복이 걸러지지 않는다.
- **작업**
  - 수정 : 아이디 중복 검사 위치
    - 이전 : `ApiV1MemberController.join`
    - 이후 : `MemberService.join`
- **설명**
  - 강사 저장소 019 커밋(19강)과 같다. 동작은 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않고, 011 테스트가 그대로 통과한다.
  - "같은 아이디로 두 번 가입할 수 없다"는 규칙은 어떤 경로로 가입하든 지켜져야 하므로 서비스에 둔다. 컨트롤러는 요청을 받아 서비스에 넘기고 응답을 만드는 일만 한다.
  - 서비스가 던진 `ServiceException("409-1", ...)` 은 008 에서 만든 처리기가 그대로 409 응답으로 바꾼다.

### 013-1 로그인 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/85b6a32d48966ca46db3cd5c85cebec6d93498e7)**
- **원인** : 사용자가 apiKey 를 외우지 않아도 되게, username·password 로 로그인하면 apiKey 를 돌려주는 API 가 필요하다. 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t3` 로그인(`user1` / `1234`) — 200, `200-1`, "유저1님 환영합니다.", `data.item` 에 회원 정보, `data.apiKey` 에 그 회원의 apiKey
    - `t4` 틀린 비밀번호 — 401, `401-2`, "비밀번호가 일치하지 않습니다."
    - `t5` 존재하지 않는 아이디 — 401, `401-1`, "존재하지 않는 아이디입니다."
- **설명**
  - 실패 이유 : `POST /api/v1/members/login` 을 처리할 메서드가 없어 세 테스트 모두 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - `t3` 은 강사 저장소 020 커밋(20강)의 로그인 테스트(참조 이름 `t2`)와 같다. `t4`, `t5` 는 참조에 없는 테스트로, 참조 020-2 구현의 실패 응답을 확인한다.

### 013-2 로그인으로 apiKey 발급

- **[링크](https://github.com/bin0421/NewSBB-6/commit/381a8caa188be5eaacb03e42cd5c747708723b8d)**
- **원인** : 013-1 테스트가 로그인 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.login(MemberLoginReqBody)` — `POST /api/v1/members/login`, 요청 본문 `username`·`password`
  - 추가 : 응답 본문 `MemberLoginResBody(item, apiKey)` — `item` 은 `MemberDto`
- **설명**
  - 강사 저장소 020-2 커밋(20강)과 같다. 013-1 테스트가 통과한다.
  - 로그인은 "신분증 발급"이다(4강). username·password 를 확인한 뒤 신분증인 apiKey 를 돌려주고, 이후 요청은 이 apiKey 로 인증한다. 그래서 username·password 는 로그인할 때 한 번만 네트워크로 보낸다.
  - 로그인은 회원 정보를 바꾸지 않으므로 `@Transactional(readOnly = true)` 이다.
  - 실행 확인 : `user2` / `1234` → `200` / "유저2님 환영합니다." / `data.apiKey` 에 36자 UUID, 틀린 비밀번호 → `401` / `401-2`
  - 21·22강(Postman 에서 로그인 응답의 apiKey 를 컬렉션 변수에 저장)은 코드 변경이 없어 단계로 만들지 않았다.

### 014-1 Authorization 헤더 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f9c898111ea3759e9f584ba6de01de26fcdfb3d7)**
- **원인** : apiKey 를 URL 파라미터(`?apiKey=`)로 보내면 주소에 그대로 드러나 서버 로그·브라우저 기록에 남기 쉽다. API 요청의 인증 정보는 보통 HTTP 헤더의 `Authorization` 에 `Bearer <키>` 형식으로 담는다(23강). 바뀐 요청 방식을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`t1`), 틀린 apiKey 테스트(`t11`)
    - 이전 : `?apiKey=<키>`
    - 이후 : 헤더 `Authorization: Bearer <키>`
  - 수정 : 본문 오류 테스트(`t7`, `t8`, `t9`) — user1 의 apiKey 를 헤더에 담아 보낸다
  - 삭제 : apiKey 파라미터 누락 테스트(`t10`) — 파라미터가 없어지므로 뺀다. 헤더가 빠진 경우는 015 에서 다시 테스트한다.
- **설명**
  - 실패 이유 : 컨트롤러가 아직 `apiKey` 파라미터를 요구하므로 `t1` 은 `Status expected:<201> but was:<400>`, `t11` 은 `Status expected:<401> but was:<400>` 로 실패한다.
  - 강사 저장소 023 커밋(23강)의 테스트 변경과 같고, `t1` 은 user2 를, `t11` 은 헤더로 보낸 무작위 UUID 를 쓴다.
  - `Bearer` 는 "소지자"라는 뜻으로, 이 토큰을 가진 사람이면 누구든 해당 권한을 쓸 수 있다는 의미다.

### 014-2 글 작성 인증을 Authorization 헤더로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9ec573fc9eacf0b9d97b5c0927e15b9fce83369a)**
- **원인** : 014-1 테스트가 apiKey 를 `Authorization: Bearer <키>` 헤더로 받으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `@NotBlank @Size(min = 30, max = 50) String apiKey` — 요청 파라미터
    - 이후 : `@NotBlank @Size(min = 30, max = 50) @RequestHeader("Authorization") String authorization` — 헤더 값에서 `"Bearer "` 를 떼어 apiKey 로 쓴다
- **설명**
  - 강사 저장소 023 커밋(23강)과 같다. 014-1 테스트가 통과한다.
  - `@RequestHeader("Authorization")` 은 같은 이름의 요청 헤더 값을 매개변수로 넣는다. 헤더 이름은 대소문자를 구분하지 않는다.
  - 헤더 길이 검사(30\~50자)는 `"Bearer "`(7자) + UUID(36자) = 43자를 기준으로 한다.
  - 실행 확인 (로그인 API 로 받은 user2 의 apiKey 사용)
    - `Authorization: Bearer <user2 키>` → `201` / `"authorName":"유저2"`
    - 없는 키 → `401` / `401-1`
    - 예전 방식 `?apiKey=` (헤더 없음) → `400` 이지만 스프링 기본 오류 본문이 나간다(`RsData` 형식이 아님). 015 에서 다룬다.
  - 24강(Postman 의 Authorization 탭에서 Bearer Token 설정)은 코드 변경이 없어 단계로 만들지 않았다.

### 015-1 Authorization 헤더 누락 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cbfd2d44338054db4aa598c75e7ef5fdee2cf59c)**
- **원인** : `Authorization` 헤더 없이 요청하면 스프링이 `MissingRequestHeaderException` 을 기본 오류 본문(`timestamp`, `status`, `error`, `path`)으로 응답한다. 다른 검사 실패처럼 `RsData` 형식(`400-1`)으로 응답하게 테스트를 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t10`("글 작성, without Authorization header") — 400, `400-1`, 메시지가 `Authorization-NotBlank-` 로 시작
- **설명**
  - 실패 이유 : 상태 코드는 400 이지만 본문이 `RsData` 형식이 아니어서 `No value at JSON path "$.resultCode"` 로 실패한다.
  - 강사 저장소 025 커밋(25강)에는 테스트가 없다. 메시지는 `헤더이름-NotBlank-설명` 형식이며, 설명 부분은 021(Rq 리팩터링)에서 바뀌므로 접두어만 검사한다. (결정 사항 11)

### 015-2 헤더 누락 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c41005058edea2a6f17696f739f6274508c29f51)**
- **원인** : 015-1 테스트가 헤더 누락을 `RsData` 형식 400 응답으로 바꾸라고 요구한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(MissingRequestHeaderException)` — 400, `400-1`, `헤더이름-NotBlank-예외 메시지`
- **설명**
  - 강사 저장소 025 커밋(25강)과 같다. 015-1 테스트가 통과한다.
  - 필수 헤더(`@RequestHeader` 는 기본이 `required = true`)가 없으면 메서드 매개변수를 만드는 단계에서 `MissingRequestHeaderException` 이 난다. 값 검사(`@NotBlank` 등)보다 먼저라 `ConstraintViolationException` 처리기로는 잡히지 않는다.
  - 다른 검사 실패와 메시지 모양을 맞추려고 검사 이름 자리에 `NotBlank` 를 넣는다.
  - 실행 확인 : 헤더 없이 작성 → `400` / `"Authorization-NotBlank-Required request header 'Authorization' for method parameter type String is not present"`
  - 26강(Postman 의 인증 정보 상속)은 코드 변경이 없어 단계로 만들지 않았다.

### 016-1 글 수정 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3c3d4593d41e5080c09268dd8630d3ff1096985b)**
- **원인** : 글 수정은 아무나 할 수 있다. 요청자가 누구인지 확인하고(인증), 그 사람이 이 글을 고칠 수 있는지 확인해야 한다(인가, 권한 체크). 작성자만 고칠 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 수정 테스트(`t2`) — 글 작성자(user1)의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : 글 수정 테스트 `t12`("글 수정, 작성자가 아닌 회원") — user2 의 apiKey 로 user1 의 글을 고치면 403, `403-1`, "글 수정 권한이 없습니다."
- **설명**
  - 실패 이유 : 수정 API 가 아직 요청자를 확인하지 않아 `t12` 가 `Status expected:<403> but was:<200>` 으로 실패한다.
  - `t2` 의 변경은 강사 저장소 027 커밋(27강)과 같고, `t12` 는 참조에 없는 테스트다.
  - 401(Unauthorized)은 "누구인지 모른다"(인증 실패), 403(Forbidden)은 "누구인지는 알지만 권한이 없다"(인가 실패)이다.

### 016-2 글 수정 인증과 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e66f5309fe1640cfa9454b4a77d41793e7b64458)**
- **원인** : 016-1 테스트가 글 수정 때 요청자를 확인하고, 작성자가 아니면 403 으로 막으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.modify`
    - 이전 : `modify(id, reqBody)`
    - 이후 : `modify(id, reqBody, @RequestHeader("Authorization") String authorization)` — apiKey 로 요청자를 찾고, 글 작성자와 다르면 `ServiceException("403-1", "글 수정 권한이 없습니다.")`
  - 수정 : `BaseEntity.equals`, `hashCode`
    - 이전 : `getClass() != o.getClass()` 이면 다르다고 보고, 필드 `id` 를 직접 비교
    - 이후 : `o instanceof BaseEntity` 인지 보고, `getId()` 로 비교
- **설명**
  - 강사 저장소 027 커밋(27강)과 같다. 016-1 테스트가 통과한다.
  - 작성자 확인은 `actor.equals(post.getAuthor())` 로 한다. `post.getAuthor()` 는 `LAZY` 라서 실제 `Member` 가 아니라 Hibernate 가 만든 프록시(`Member` 를 상속한 다른 클래스)일 수 있다.
    - 이전 `equals` 는 클래스가 다르면 바로 `false` 이고, 프록시 객체의 `id` 필드는 비어 있어(값은 실제 엔티티가 가짐) 필드를 직접 비교해도 틀린다.
    - 컨트롤러만 먼저 바꿔 보니 작성자 본인의 수정(`t2`)이 `Status expected:<200> but was:<403>` 으로 실패했다. `equals` 를 고친 뒤 통과한다.
    - `getId()` 는 프록시에서도 실제 id 를 돌려주므로 프록시와 실제 엔티티를 같은 회원으로 본다.
  - 인증(apiKey → 회원)을 먼저 하고, 글을 찾은 뒤 인가(작성자 비교)를 한다.
  - 실행 확인 : 작성자 user1 의 키로 1번 글 수정 → `200`, user2 의 키 → `403` / `403-1`

### 017-1 글 삭제 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d7a1ee88dc6e63b997cbcb2ece896a62490fba67)**
- **원인** : 글 삭제도 아무나 할 수 있다. 작성자만 삭제할 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 삭제 테스트(`t3`) — 글 작성자의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : 글 삭제 테스트 `t13`("글 삭제, 작성자가 아닌 회원") — user2 의 apiKey 로 user1 의 글을 지우면 403, `403-1`, "글 삭제 권한이 없습니다."
- **설명**
  - 실패 이유 : 삭제 API 가 아직 요청자를 확인하지 않아 `t13` 이 `Status expected:<403> but was:<200>` 으로 실패한다.
  - `t3` 의 변경은 강사 저장소 028 커밋(28강)과 같고, `t13` 은 참조에 없는 테스트다.
  - 참조 028 의 구현은 삭제를 막을 때도 "글 수정 권한이 없습니다." 라고 응답한다(수정 코드를 복사한 것으로 보임). 이 저장소는 "글 삭제 권한이 없습니다." 로 정했다. (결정 사항 11)

### 017-2 글 삭제 인증과 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e5589377b54ca0881274502a47f930d53bb50435)**
- **원인** : 017-1 테스트가 글 삭제 때 요청자를 확인하고, 작성자가 아니면 403 으로 막으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.delete`
    - 이전 : `delete(id)`
    - 이후 : `delete(id, @RequestHeader("Authorization") String authorization)` — apiKey 로 요청자를 찾고, 글 작성자와 다르면 `ServiceException("403-1", "글 삭제 권한이 없습니다.")`
- **설명**
  - 강사 저장소 028 커밋(28강)과 같고, 권한이 없을 때의 메시지만 "글 삭제 권한이 없습니다." 로 바꿨다. 017-1 테스트가 통과한다.
  - 수정(016-2)과 같은 순서다 : 헤더로 인증 → 글 조회 → 작성자 비교로 인가. 이제 글 작성·수정·삭제 세 곳에 같은 인증 코드가 반복된다.
  - 실행 확인 : user2 의 키로 1번 글 삭제 → `403` / "글 삭제 권한이 없습니다.", 작성자 user1 의 키 → `200`

### 018-1 댓글 작성 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/02a0bc62d8a0964ee4e476430226ddff706be619)**
- **원인** : 댓글 작성자는 아직 5강의 임시 코드대로 `user1` 로 고정돼 있다. 글처럼 `Authorization` 헤더의 apiKey 로 작성자를 정하게 테스트를 먼저 적는다.
- **작업**
  - 수정 : 댓글 작성 테스트(`t5`)
    - 이전 : 헤더 없음, 작성자 `user1` 기대
    - 이후 : user2 의 apiKey 를 `Authorization: Bearer` 헤더로 보내고, 작성자 `user2` 기대
- **설명**
  - 실패 이유 : 컨트롤러가 헤더를 보지 않고 작성자를 user1 로 고정하므로 `expected: "user2" but was: "user1"` 로 실패한다.
  - 강사 저장소 029 커밋(29강)의 테스트는 user1 의 키를 쓴다. 고정 작성자와 같으면 구현 전에도 통과하므로 user2 로 바꿨다. (결정 사항 10)

### 018-2 댓글 작성자를 Authorization 헤더로 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/5700dda9267c066f00b963d5ccb390d5144307a8)**
- **원인** : 018-1 테스트가 댓글 작성자를 `Authorization` 헤더의 apiKey 로 정하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostCommentController.write`
    - 이전 : `write(postId, reqBody)` — 작성자 `user1` 고정
    - 이후 : `write(postId, reqBody, @RequestHeader("Authorization") String authorization)` — apiKey 로 요청자를 찾아 작성자로 지정, 없으면 `401-1`
- **설명**
  - 강사 저장소 029 커밋(29강)과 같다. 018-1 테스트가 통과한다.
  - 5강에서 넣은 임시 코드(`findByUsername("user1")`)가 이제 모두 사라졌다.
  - 댓글 컨트롤러에는 `@Validated` 가 없어 헤더 매개변수의 `@NotBlank`, `@Size` 검사는 실제로 돌지 않는다(참조와 같음). 헤더가 아예 없으면 015 의 처리기가 400 으로 응답한다.
  - 실행 확인 : user2 의 키로 댓글 작성 → `201` / `"authorName":"유저2"`, 헤더 없이 → `400` / `Authorization-NotBlank-...`

### 019-1 댓글 수정·삭제 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cde74b50fdd42bf305ebe2b10ce2fe19e451fe57)**
- **원인** : 댓글 수정·삭제도 아무나 할 수 있다. 댓글 작성자만 고치고 지울 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 댓글 삭제·수정 테스트(`t3`, `t4`) — 댓글 작성자의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : `t6`("댓글 삭제, 작성자가 아닌 회원") — 403, `403-1`, "댓글 삭제 권한이 없습니다."
  - 추가 : `t7`("댓글 수정, 작성자가 아닌 회원") — 403, `403-1`, "댓글 수정 권한이 없습니다."
- **설명**
  - 실패 이유 : 댓글 수정·삭제 API 가 아직 요청자를 확인하지 않아 `t6`, `t7` 이 `Status expected:<403> but was:<200>` 으로 실패한다.
  - `t3`, `t4` 의 변경은 강사 저장소 030 커밋(30강)과 같고, `t6`, `t7` 은 참조에 없는 테스트다. 1번 댓글의 작성자는 user1 이므로 user2 로 시도한다.

### 019-2 댓글 수정·삭제 인증과 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c131a4a84123c443434ff408fabfc44bb798b2e7)**
- **원인** : 019-1 테스트가 댓글 수정·삭제 때 요청자를 확인하고, 댓글 작성자가 아니면 403 으로 막으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostCommentController.delete`, `modify` — `@RequestHeader("Authorization") String authorization` 을 받아 apiKey 로 요청자를 찾고, 댓글 작성자와 다르면 `ServiceException("403-1", "댓글 삭제 권한이 없습니다." / "댓글 수정 권한이 없습니다.")`
- **설명**
  - 강사 저장소 030 커밋(30강)과 같다. 019-1 테스트가 통과한다.
  - 권한은 글 작성자가 아니라 댓글 작성자(`postComment.getAuthor()`)와 비교한다. 016-2 에서 고친 `equals` 덕분에 지연 로딩 프록시와도 맞게 비교된다.
  - 이제 글 작성·수정·삭제, 댓글 작성·수정·삭제 여섯 곳에 "헤더에서 apiKey 꺼내기 → 회원 찾기 → 없으면 401" 코드가 똑같이 반복된다. 020, 021 에서 한곳으로 모은다.
  - 실행 확인 : 1번 댓글(작성자 user1)을 user2 의 키로 수정·삭제 → `403`, user1 의 키 → `200`

### 020 요청 스코프 Rq 빈 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/72e8c9a2f7984b14e85d2fb8b7d54f14b77ba40c)**
- **원인** : 여섯 개 컨트롤러 메서드가 "헤더에서 apiKey 꺼내기 → 회원 찾기" 코드를 똑같이 반복한다. 컨트롤러들이 함께 쓰는 요청 관련 기능을 모아 둘 곳이 필요하다.
- **작업**
  - 추가 : `Rq`(`com.back.global.rq`) — `@Component` + `@RequestScope`, 아직 `null` 을 돌려주는 `getActor()` 하나만 둔다
- **설명**
  - 강사 저장소 031(31강)과 032(32강)를 합친 단계다. 031 은 `Rq` 를 추가하면서 글 목록 조회에 확인용 `System.out.println` 두 줄을 넣고, 032 는 그 출력을 다시 뺀다. 두 커밋을 합치면 `Rq` 클래스 추가만 남는다. (결정 사항 11)
  - `@RequestScope` 빈은 HTTP 요청마다 새로 만들어지고 요청이 끝나면 사라진다. 그래서 "이번 요청을 보낸 사람" 같은 요청별 상태를 다루기에 맞다. 기본 스코프(싱글톤) 빈은 애플리케이션에 하나뿐이다.
  - 싱글톤인 컨트롤러에 요청 스코프 빈을 주입하면 실제 `Rq` 대신 프록시가 들어간다. 프록시는 호출될 때마다 지금 처리 중인 요청의 `Rq` 를 찾아 넘겨 준다. 한 요청 안에서 여러 번 접근해도 같은 `Rq` 를 쓴다(32강).
  - 확인 (커밋하지 않은 031 의 출력 코드로 실행) : 글 목록을 세 번 요청하니 `memberService` 는 세 번 모두 같은 객체(`MemberService@4f50e974`)였고, `rq` 는 요청마다 다른 객체(`Rq@688943a9`, `Rq@1e0b6554`, `Rq@37c8f1ed`)였다.
  - 아직 `Rq` 를 쓰는 곳은 없어 동작은 바뀌지 않는다. 모든 테스트가 그대로 통과한다.

### 021 인증 코드를 Rq 로 모으기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c459181f66e4927e47f9426f55d3386989339e6f)**
- **원인** : 글·댓글 컨트롤러의 여섯 메서드가 `Authorization` 헤더를 받아 apiKey 를 꺼내고 회원을 찾는 코드를 똑같이 반복한다. 020 에서 만든 `Rq` 로 모은다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : `null` 반환
    - 이후 : `HttpServletRequest` 에서 `Authorization` 헤더를 읽어 `"Bearer "` 를 떼고 `MemberService.findByApiKey` 로 회원을 찾는다
  - 수정 : 글 작성·수정·삭제, 댓글 작성·수정·삭제
    - 이전 : `@RequestHeader("Authorization") String authorization` 매개변수 + `memberService.findByApiKey(...)`
    - 이후 : `Member actor = rq.getActor();`
  - 수정 : 두 컨트롤러의 의존성 `MemberService` → `Rq`
- **설명**
  - 강사 저장소 033 커밋(33강)의 구조를 따르되, 오류 응답은 바꾸지 않는 순수 리팩터링으로 했다. 테스트를 바꾸지 않았고 모두 통과한다. (결정 사항 11)
    - 참조 033 은 헤더 없음 `401-1`, Bearer 형식 아님 `401-2`, 없는 키 `401-3` "API 키가 유효하지 않습니다." 로 응답을 바꾼다.
    - 이 저장소 : 없는 키는 그대로 401 / `401-1` "존재하지 않는 apiKey 입니다.", 헤더 없음은 400 / `400-1` / `Authorization-NotBlank-` 형식을 유지하고 뒤 문구만 "Authorization 헤더가 존재하지 않습니다." 이다. (스프링 예외가 아니라 `Rq` 가 직접 판단하므로 스프링 문구를 쓸 수 없다)
  - `Rq` 는 요청 스코프 빈이라 필드의 `HttpServletRequest` 가 언제나 지금 처리 중인 요청이다. 컨트롤러는 "지금 요청한 사람"을 `rq.getActor()` 한 줄로 얻는다.
  - 달라진 점 : 헤더 길이 검사(`@Size(min = 30, max = 50)`)는 매개변수와 함께 사라졌다. 길이가 맞지 않는 키도 회원 조회에서 걸러져 `401-1` 이 된다. 015 의 `MissingRequestHeaderException` 처리기는 이제 헤더를 `@RequestHeader` 로 받는 곳이 없어 쓰이지 않는다(참조와 같이 남겨 둠).
  - 실행 확인 : user2 의 키로 글 작성 → `201`, 헤더 없음 → `400` / "Authorization-NotBlank-Authorization 헤더가 존재하지 않습니다.", 없는 키 → `401` / `401-1`, 남의 글 수정 → `403`, 자기 댓글 삭제 → `200`
  - 34강(Rq 는 컨트롤러 수준의 중복 코드를 모아 두는 역할)은 코드 변경이 없어 단계로 만들지 않았다.

### 022 Rq 의 요청 스코프 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3330ad385195aed70f94562e0bdb4cb8f44d61ee)**
- **원인** : `Rq` 는 요청마다 새로 만들어진다(`@RequestScope`). 그런데 `Rq` 는 요청 정보를 필드에 저장하지 않고 `HttpServletRequest` 를 읽기만 하므로, 요청마다 새 객체를 만들 필요가 없다(35강).
- **작업**
  - 삭제 : `Rq` 의 `@RequestScope`
- **설명**
  - 강사 저장소 035 커밋(35강)과 같다. 동작은 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않고 모두 통과한다.
  - 이제 `Rq` 는 싱글톤이다. 그래도 필드의 `HttpServletRequest` 는 스프링이 넣어 준 프록시라서, 호출되는 순간 지금 처리 중인 요청 객체로 연결된다. (강의 비유 : 직원 `Rq` 는 한 명이지만, 지금 응대 중인 손님에 맞춰 바뀌는 "마법의 카드키"를 들고 있다)
  - 다만 요청별 값(예: 찾은 회원)을 `Rq` 의 필드에 저장하기 시작하면 요청끼리 값이 섞이므로 그때는 다시 `@RequestScope` 가 필요하다.
  - 실행 확인 : user2 의 키로 1번 글 수정 → `403`, 바로 다음 요청에서 user1 의 키로 댓글 삭제 → `200`. 싱글톤 `Rq` 가 요청마다 맞는 요청자를 찾는다.

### 023-1 삭제 권한 응답 코드 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b1ea99fead53d6fc114393a8648e5adbe712f453)**
- **원인** : 수정 권한 없음과 삭제 권한 없음이 같은 `403-1` 이라 `resultCode` 만으로는 어떤 권한이 없는지 구분할 수 없다. 36강에서 권한 체크를 엔티티로 옮기면서 삭제를 `403-2` 로 나누므로, 바뀐 응답을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 삭제 권한 테스트(`t13`), 댓글 삭제 권한 테스트(`t6`)
    - 이전 : `403-1`
    - 이후 : `403-2`
- **설명**
  - 실패 이유 : 아직 삭제도 `403-1` 로 응답하므로 두 테스트가 `JSON path "$.resultCode" expected:<403-2> but was:<403-1>` 로 실패한다.
  - 강사 저장소 036 커밋(36강)은 테스트 없이 코드만 바꾼다. 삭제 권한 테스트는 38·39강에 나오지만, 이 저장소는 017·019 에서 이미 넣었으므로 그 테스트의 기대값을 바꾼다. (결정 사항 12, 13)

### 023-2 권한 체크를 엔티티로 옮김

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1628fcaaeee45ea5099971e5f495adf3685e12da)**
- **원인** : 023-1 테스트가 삭제 권한 없음을 `403-2` 로 요구한다. 또 "작성자만 고치고 지울 수 있다"는 규칙이 컨트롤러 네 곳에 흩어져 있다.
- **작업**
  - 추가 : `Post.checkActorCanModify(actor)`(`403-1` "글 수정 권한이 없습니다."), `Post.checkActorCanDelete(actor)`(`403-2` "글 삭제 권한이 없습니다.")
  - 추가 : `PostComment.checkActorCanModify(actor)`(`403-1`), `PostComment.checkActorCanDelete(actor)`(`403-2`)
  - 수정 : 글·댓글 수정·삭제 컨트롤러
    - 이전 : `if (!actor.equals(post.getAuthor())) throw new ServiceException(...)`
    - 이후 : `post.checkActorCanModify(actor)` 등 엔티티 메서드 호출
- **설명**
  - 강사 저장소 036 커밋(36강)과 같다. 글 삭제 메시지는 017 에서 정한 "글 삭제 권한이 없습니다." 를 유지했다. 023-1 테스트가 통과한다.
  - 권한 체크는 "이 글을 누가 고칠 수 있는가"라는 비즈니스 규칙이고, 그 판단에 필요한 정보(작성자)를 글 자신이 가지고 있다. 그래서 컨트롤러가 아니라 엔티티에 둔다. 비즈니스 로직을 담을 수 있는 곳은 서비스와 엔티티다(36강).
  - 인증(너 누구야?)은 `Rq` 가, 인가(너 이거 할 수 있어?)는 엔티티가 맡는다.
  - 실행 확인 : user2 가 1번 글 삭제 → `403-2`, 1번 댓글 삭제 → `403-2`, 1번 댓글 수정 → `403-1`

### 024-1 인증 정보 없음 응답 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/81b239e42aa63e5c5ef502c25d4d4d54822025b2)**
- **원인** : 인증 정보 없이 글을 쓰면 400(잘못된 요청) `Authorization-NotBlank-...` 로 응답한다. 하지만 이것은 요청 형식이 틀린 것이 아니라 "누구인지 모르는" 상황이므로 401 이 맞고, 사용자에게는 "로그인 후 이용해주세요." 가 더 알맞은 안내다(37강).
- **작업**
  - 수정 : 헤더 없는 글 작성 테스트(`t10`)
    - 이전 : 400, `400-1`, 메시지가 `Authorization-NotBlank-` 로 시작
    - 이후 : 401, `401-1`, "로그인 후 이용해주세요."
- **설명**
  - 실패 이유 : `Rq` 가 아직 400 으로 응답하므로 `Status expected:<401> but was:<400>` 으로 실패한다.
  - 강사 저장소 037 커밋(37강)의 테스트(참조 이름 `t10`, "글 쓰기, without authorization header")와 같은 기대값이다. 021 에서 유지했던 응답을 이 강의에서 참조대로 바꾼다. (결정 사항 13)
  - 권한·인증 체크는 개발자가 직접 짜는 코드라 실수하기 쉬우므로, 어노테이션으로 처리되는 값 검사보다 테스트를 꼼꼼히 만드는 것이 좋다(37강).

### 024-2 인증 정보 없음 응답을 401 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b1dfd8b83ebbd5e602f2bbb0d076a22401ba9866)**
- **원인** : 024-1 테스트가 인증 정보가 없으면 401 / `401-1` "로그인 후 이용해주세요." 로 응답하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()` 의 헤더 없음 응답
    - 이전 : `ServiceException("400-1", "Authorization-NotBlank-Authorization 헤더가 존재하지 않습니다.")`
    - 이후 : `ServiceException("401-1", "로그인 후 이용해주세요.")`
- **설명**
  - 강사 저장소 037 커밋(37강)과 같다. 024-1 테스트가 통과한다.
  - `Rq` 를 쓰는 모든 API(글·댓글 작성·수정·삭제)가 같은 응답을 받는다. 한곳에 모아 둔 덕분에 한 줄만 바꾸면 된다.
  - 아직 없는 apiKey 도 `401-1`("존재하지 않는 apiKey 입니다.")이라 두 경우의 코드가 같다. 025 에서 없는 키를 `401-3` 으로 나눈다.
  - 실행 확인 : 헤더 없이 글 작성·댓글 삭제 → 둘 다 `401` / "로그인 후 이용해주세요."

### 025-1 잘못된 인증 헤더 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/682d3ce9f81b7c280d03529e1a0856e3e38ae9a2)**
- **원인** : 인증 실패 이유가 응답에 잘 드러나지 않는다. 없는 apiKey 도 인증 정보 없음과 같은 `401-1` 이고, `Bearer ` 없이 키만 보내도 통과한다. 실패 이유마다 다른 코드로 응답하도록 테스트를 먼저 적는다.
- **작업**
  - 수정 : 없는 apiKey 테스트(`t11`)
    - 이전 : `401-1` "존재하지 않는 apiKey 입니다."
    - 이후 : `401-3` "API 키가 유효하지 않습니다."
  - 추가 : `t14`("글 작성, with not Bearer authorization header") — `Authorization` 헤더에 `Bearer ` 없이 키만 보내면 401, `401-2`, "Authorization 헤더가 Bearer 형식이 아닙니다."
- **설명**
  - 실패 이유 : `t11` 은 `JSON path "$.resultCode" expected:<401-3> but was:<401-1>`. `t14` 는 `Rq` 가 `"Bearer "` 를 `replace` 로 지우기만 해서 접두어가 없어도 키가 그대로 쓰여 `Status expected:<401> but was:<201>` 로 글이 작성돼 버린다.
  - 기대값은 강사 저장소 038 커밋(38강, "글 쓰기, with wrong authorization header")과 033 의 `Rq` 응답이다. `t14` 는 참조에 없는 테스트로, 참조 `Rq` 의 `401-2` 검사를 확인한다.
  - 코드 정리 : 인증 정보 없음 `401-1`, 형식 틀림 `401-2`, 키 틀림 `401-3`.

### 025-2 Bearer 형식 검사와 없는 apiKey 응답 변경

- **[링크](https://github.com/bin0421/NewSBB-6/commit/76c65adcbf9c548c4470b0885cde094a56d1b3de)**
- **원인** : 025-1 테스트가 `Bearer` 형식이 아니면 `401-2`, 없는 apiKey 면 `401-3` 으로 응답하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : `replace("Bearer ", "")` 로 접두어를 지우고, 없는 키는 `401-1` "존재하지 않는 apiKey 입니다."
    - 이후 : `startsWith("Bearer ")` 가 아니면 `401-2`, 접두어 뒤를 `substring(...).trim()` 으로 잘라 apiKey 로 쓰고, 없는 키는 `401-3` "API 키가 유효하지 않습니다."
- **설명**
  - 이 단계의 `Rq` 는 강사 저장소 037 커밋 시점의 `Rq` 와 같다. (참조는 033 에서 이미 이 형태로 바꿨고, 이 저장소는 021 에서 응답을 유지했다가 37·38강에서 바꾼다 — 결정 사항 13) 025-1 테스트가 통과한다.
  - `replace` 는 문자열 어디에 있든 `"Bearer "` 를 지우고, 없으면 그대로 둔다. 그래서 키만 보내도 통과했다. 이제 맨 앞이 `"Bearer "` 인지 먼저 확인한다.
  - 실행 확인 : 접두어 없이 키만 → `401-2`, `Bearer wrong-api-key` → `401-3`, `Bearer <user2 키>` → `201`

### 025-3 글 권한 메시지 번호 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dd244affd27081eca0e72104cfde9fafd7f64a36)**
- **원인** : 권한이 없다는 응답만으로는 어느 글에 대한 권한이 없는지 알 수 없다. 메시지에 글 번호를 넣도록 테스트를 먼저 바꾼다.
- **작업**
  - 수정 : 글 수정·삭제 권한 테스트(`t12`, `t13`)
    - 이전 : "글 수정 권한이 없습니다.", "글 삭제 권한이 없습니다."
    - 이후 : "1번 글 수정 권한이 없습니다.", "1번 글 삭제 권한이 없습니다." (`"%d번 ...".formatted(id)`)
- **설명**
  - 실패 이유 : 아직 번호 없는 메시지라 `JSON path "$.msg" expected:<1번 글 수정 권한이 없습니다.> but was:<글 수정 권한이 없습니다.>` 로 두 테스트가 실패한다.
  - 기대값은 강사 저장소 038-2, 038-3 커밋(38강, "글 수정/삭제, without permission")과 같다. 참조는 이 테스트를 새로 넣고 user3 을 쓰지만, 이 저장소는 016·017 의 테스트(user2)의 기대값만 바꾼다. (결정 사항 12)

### 025-4 글 권한 메시지에 글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cf7861add70c0e96db250c1cd43c766e26e8e4e1)**
- **원인** : 025-3 테스트가 글 권한 메시지에 글 번호를 요구한다.
- **작업**
  - 수정 : `Post.checkActorCanModify`, `checkActorCanDelete` 의 메시지
    - 이전 : "글 수정 권한이 없습니다.", "글 삭제 권한이 없습니다."
    - 이후 : "%d번 글 수정 권한이 없습니다.", "%d번 글 삭제 권한이 없습니다." (`getId()`)
- **설명**
  - 강사 저장소 038-2 커밋(38강)의 글 부분과 같다. 참조는 같은 커밋에서 댓글 메시지도 바꾸지만, 댓글 테스트는 39강에서 바꾸므로 댓글 메시지는 026-2 에서 바꾼다. (결정 사항 13) 025-3 테스트가 통과한다.
  - 권한 체크가 엔티티에 있으므로(023-2) 엔티티가 자기 번호(`getId()`)를 바로 메시지에 넣을 수 있다.
  - 실행 확인 : user2 가 1번 글 삭제 → `403-2` / "1번 글 삭제 권한이 없습니다.", 댓글은 아직 번호 없음

### 026-1 댓글 권한 메시지 번호 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3ee17823246d2a3b67911bb32ed159ca1600ca02)**
- **원인** : 글처럼 댓글 권한 메시지에도 어느 댓글인지 번호를 넣도록 테스트를 먼저 바꾼다.
- **작업**
  - 수정 : 댓글 삭제·수정 권한 테스트(`t6`, `t7`)
    - 이전 : "댓글 삭제 권한이 없습니다.", "댓글 수정 권한이 없습니다."
    - 이후 : "1번 댓글 삭제 권한이 없습니다.", "1번 댓글 수정 권한이 없습니다."
- **설명**
  - 실패 이유 : 아직 번호 없는 메시지라 `JSON path "$.msg" expected:<1번 댓글 삭제 권한이 없습니다.> but was:<댓글 삭제 권한이 없습니다.>` 로 두 테스트가 실패한다.
  - 기대값은 강사 저장소 039, 039-2 커밋(39강, "댓글 수정/삭제, without permission")과 같다. 참조는 테스트를 새로 넣지만, 이 저장소는 019 의 테스트 기대값만 바꾼다.

### 026-2 댓글 권한 메시지에 댓글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6c80151859cd75916a52a7c6cd40700f540ce56f)**
- **원인** : 026-1 테스트가 댓글 권한 메시지에 댓글 번호를 요구한다.
- **작업**
  - 수정 : `PostComment.checkActorCanModify`, `checkActorCanDelete` 의 메시지
    - 이전 : "댓글 수정 권한이 없습니다.", "댓글 삭제 권한이 없습니다."
    - 이후 : "%d번 댓글 수정 권한이 없습니다.", "%d번 댓글 삭제 권한이 없습니다." (`getId()`)
- **설명**
  - 강사 저장소 038-2 커밋(38강)의 댓글 부분과 같다. 026-1 테스트가 통과한다.
  - 이제 글·댓글의 권한 응답이 강사 저장소 039-2 시점과 같다 : 수정 `403-1`, 삭제 `403-2`, 메시지에 번호.
  - 실행 확인 : user2 가 1번 댓글 삭제 → `403-2` / "1번 댓글 삭제 권한이 없습니다.", 수정 → `403-1` / "1번 댓글 수정 권한이 없습니다."

### 027-1 내 정보 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ad9b66ec6210016820f49554e343b20c782856ab)**
- **원인** : 클라이언트가 지금 로그인한 사람이 누구인지(이름 등) 알아낼 방법이 없다. 인증 정보로 자기 정보를 돌려주는 "내 정보" API 를 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t6` 내 정보 — user1 의 apiKey 로 `GET /api/v1/members/me` → 200, `200-1`, "유저1님의 정보입니다.", `data` 에 회원 id·날짜·이름
    - `t7` 내 정보, 로그인하지 않음 — 인증 정보 없이 요청 → 401, `401-1`, "로그인 후 이용해주세요."
- **설명**
  - 실패 이유 : `GET /api/v1/members/me` 를 처리할 메서드가 없어 두 테스트 모두 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - `t6` 은 강사 저장소 040 커밋(40강)의 테스트(참조 이름 `t3`)와 같다. `t7` 은 참조에 없는 테스트로, 강의의 "로그인 안했을 때" 경우를 확인한다.

### 027-2 내 정보 API

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0d9c5bbb545dfcfe378d8bd6601b6c745c795cd8)**
- **원인** : 027-1 테스트가 "내 정보" API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.me()` — `GET /api/v1/members/me`, `rq.getActor()` 로 찾은 회원을 `MemberDto` 로 응답
  - 수정 : 회원 컨트롤러에 `Rq` 주입, `org.springframework.web.bind.annotation` 개별 import 를 `*` 로
- **설명**
  - 강사 저장소 040-2 커밋(40강)과 같다. 027-1 테스트가 통과한다.
  - 요청자 확인은 `Rq` 가 하므로, 로그인하지 않았거나 키가 틀리면 다른 API 와 똑같이 `401-1`·`401-2`·`401-3` 으로 응답한다.
  - 회원 id 를 주소에 넣지 않고 `/me` 로 하는 이유 : 대상이 언제나 "요청한 본인"이라 인증 정보만으로 정해진다. 다른 사람의 id 를 넣어 남의 정보를 보는 일이 생기지 않는다.
  - 실행 확인 : user2 의 키로 요청 → `200` / "유저2님의 정보입니다.", 인증 정보 없이 → `401-1`
  - 41~47강(로컬 스토리지, XSS 공격으로 apiKey 를 빼앗기는 시나리오, 쿠키와 HttpOnly 쿠키, 앱은 헤더·웹은 쿠키)은 코드 변경이 없어 단계로 만들지 않았다.

### 028-1 로그인 쿠키 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a74d3d0db879e92ffefef69fcbe5c52b3203a15e)**
- **원인** : 브라우저는 로그인으로 받은 apiKey 를 로컬 스토리지에 저장하는데, 로컬 스토리지는 자바스크립트로 읽을 수 있어 XSS 공격으로 apiKey 를 빼앗길 수 있다(42·43강). 쿠키는 서버가 `Set-Cookie` 로 만들 수 있고 요청마다 브라우저가 자동으로 보내 준다(44강). 로그인할 때 apiKey 를 쿠키로도 내려 주도록 테스트를 먼저 적는다.
- **작업**
  - 수정 : 로그인 테스트(`t3`) — 응답에 `apiKey` 쿠키가 있고, 그 값이 회원의 apiKey 인지 검사
- **설명**
  - 실패 이유 : 아직 쿠키를 만들지 않아 `getCookie("apiKey")` 가 `null` 이라 `NullPointerException: Cannot invoke "jakarta.servlet.http.Cookie.getValue()" because "apiKeyCookie" is null` 로 실패한다.
  - 강사 저장소 048 커밋(48강)의 테스트 변경과 같다.
  - `andExpect` 에 람다를 넘기면 `MvcResult` 로 응답 객체(`MockHttpServletResponse`)를 직접 검사할 수 있다.

### 028-2 로그인 때 apiKey 쿠키 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e6aec64604f5270987980b727b9c78c4192d9477)**
- **원인** : 028-1 테스트가 로그인 응답에 `apiKey` 쿠키를 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.login`
    - 이전 : `login(reqBody)`
    - 이후 : `login(reqBody, HttpServletResponse response)` — 로그인에 성공하면 `response.addCookie(new Cookie("apiKey", member.getApiKey()))`
- **설명**
  - 강사 저장소 048-2 커밋(48강)과 같다. 028-1 테스트가 통과한다.
  - 스프링 MVC 는 요청마다 `HttpServletRequest`(받은 편지)와 `HttpServletResponse`(보낼 편지)를 한 쌍 만든다(48강). 컨트롤러 메서드 매개변수에 `HttpServletResponse` 를 적으면 그 응답 객체를 받는다.
  - `addCookie` 는 응답 헤더에 `Set-Cookie` 를 추가하고, 브라우저는 그 쿠키를 저장했다가 이후 요청에 자동으로 붙인다.
  - 응답 본문의 `data.apiKey` 는 그대로 둔다. 쿠키를 못 쓰는 앱은 본문의 apiKey 를 `Authorization` 헤더로 보내면 된다(47강).
  - 실행 확인 : user2 로그인 → `200`, 응답 헤더 `Set-Cookie: apiKey=<UUID>`

### 028-3 쿠키 생성 코드를 Rq 로 옮김

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8825096230771eb2dae49d61208b5632a4fbc597)**
- **원인** : 쿠키를 만드는 코드(`HttpServletResponse` 를 매개변수로 받아 `new Cookie(...)` 를 `addCookie`)는 앞으로 다른 곳에서도 쓰이고, 쿠키 설정(경로, HttpOnly 등)이 붙으면 더 길어진다. 요청을 읽는 일처럼 응답에 쓰는 일도 `Rq` 에 모은다.
- **작업**
  - 추가 : `Rq.setCookie(name, value)`, `Rq` 에 `HttpServletResponse resp` 주입
  - 수정 : `ApiV1MemberController.login`
    - 이전 : `login(reqBody, HttpServletResponse response)` + `response.addCookie(new Cookie("apiKey", ...))`
    - 이후 : `login(reqBody)` + `rq.setCookie("apiKey", member.getApiKey())`
- **설명**
  - 강사 저장소 048-3 커밋(48강)과 같다. 동작은 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않고 모두 통과한다.
  - `Rq` 는 싱글톤이지만 주입된 `HttpServletResponse` 도 `HttpServletRequest` 처럼 프록시라서, 지금 처리 중인 요청의 응답 객체로 연결된다(022 참고).
  - 회원 컨트롤러에 쓰이지 않는 `Cookie`, `HttpServletResponse` import 가 남아 있다(참조와 같음).
  - 실행 확인 : user2 로그인 → `200`, `Set-Cookie: apiKey=<UUID>` (028-2 와 같음)

### 029-1 쿠키 경로·HttpOnly 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/08851db5fda0fbff3e4810208fe6025b4547002e)**
- **원인** : 지금 쿠키에는 경로(path)와 HttpOnly 설정이 없다.
  - 경로가 없으면 브라우저는 쿠키를 만든 요청의 경로(`/api/v1/members`) 아래에만 쿠키를 보내므로, 글 API(`/api/v1/posts`)에는 apiKey 쿠키가 가지 않는다.
  - HttpOnly 가 아니면 자바스크립트(`document.cookie`)로 쿠키를 읽을 수 있어 XSS 로 빼앗길 수 있다(46강).
  - 두 설정을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 로그인 테스트(`t3`) — `apiKey` 쿠키의 `path` 가 `/`, `HttpOnly` 가 `true` 인지 검사
- **설명**
  - 실패 이유 : 쿠키에 경로가 없어 `expected: "/" but was: null` 로 실패한다.
  - 강사 저장소 049 커밋(49강)의 테스트 변경과 같다.

### 029-2 쿠키 경로·HttpOnly 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/5ea10e83ae01eb5184a43e968fc2c35f4a373c70)**
- **원인** : 029-1 테스트가 `apiKey` 쿠키에 `path=/` 와 `HttpOnly` 를 요구한다.
- **작업**
  - 수정 : `Rq.setCookie` — 쿠키를 만든 뒤 `setPath("/")`, `setHttpOnly(true)` 를 설정하고 응답에 추가
- **설명**
  - 강사 저장소 049-2 커밋(49강)과 같다. 029-1 테스트가 통과한다.
  - `path=/` : 사이트의 모든 경로 요청에 쿠키가 따라간다. 이제 어떤 API 를 부르든 apiKey 쿠키가 함께 간다(50강).
  - `HttpOnly` : 자바스크립트로 읽을 수 없지만 브라우저는 여전히 자동으로 보낸다. HttpOnly 쿠키 = 로컬 스토리지의 영속성 + 자동 전송 + XSS 방어(46강).
  - 쿠키 설정이 `Rq.setCookie` 한곳에 있어서(028-3) 컨트롤러는 바꾸지 않았다.
  - 실행 확인 : user2 로그인 → `Set-Cookie: apiKey=<UUID>; Path=/; HttpOnly`. 이 쿠키만 담아 `/api/v1/members/me`, `/api/v1/posts` 를 부르면 아직 서버가 쿠키를 읽지 않아 `401-1` 이다. (030 에서 다룬다)

### 030-1 쿠키 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1617e436fccd4125a2a6c3a865fdb1ab73a23fcf)**
- **원인** : 브라우저는 로그인 뒤 모든 요청에 apiKey 쿠키를 자동으로 붙이지만, 서버는 `Authorization` 헤더만 본다. 웹(쿠키)과 앱(헤더) 모두에서 쓸 수 있게 쿠키로도 인증되도록 테스트를 먼저 적는다(47강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t8`("내 정보, with apiKey Cookie") — `Authorization` 헤더 없이 `apiKey` 쿠키만 담아 `GET /api/v1/members/me` → 200, "유저1님의 정보입니다."
- **설명**
  - 실패 이유 : `Rq` 가 쿠키를 보지 않아 인증 정보가 없다고 보고 `Status expected:<200> but was:<401>` 로 실패한다.
  - 강사 저장소 051 커밋(51강)의 테스트(참조 이름 `t4`)와 같다.

### 030-2 apiKey 쿠키로도 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f44e35ac59b2667b9c35822afd8a899b7ad306cf)**
- **원인** : 030-1 테스트가 `Authorization` 헤더가 없으면 `apiKey` 쿠키로 인증하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : `Authorization` 헤더만 확인. 없으면 `401-1`
    - 이후 : 헤더가 있으면 지금처럼 `Bearer` 형식을 확인해 apiKey 를 꺼내고, 없으면 `req.getCookies()` 에서 이름이 `apiKey` 인 쿠키 값을 찾는다. 둘 다 없으면(빈 값) `401-1`
- **설명**
  - 강사 저장소 051-2 커밋(51강)과 같고, 이 단계의 `Rq` 는 참조 051-2 의 `Rq` 와 똑같다. 030-1 테스트를 포함해 모든 테스트가 통과한다.
  - 헤더가 우선이다. 앱은 헤더로, 웹 브라우저는 자동으로 붙는 쿠키로 인증한다(47강).
  - `req.getCookies()` 는 쿠키가 하나도 없으면 빈 배열이 아니라 `null` 을 돌려주므로 먼저 `null` 을 확인한다. (031-1 에서 `Optional` 로 바꾼다)
  - 실행 확인 : user2 로그인으로 받은 쿠키만 담아(헤더 없이) 요청 → `/api/v1/members/me` `200` "유저2님의 정보입니다.", 글 작성 `201` `"authorName":"유저2"`

### 031-1 쿠키 목록 null 처리를 Optional 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/215bc02b977c0fdd825ddc5ada208f55c0d8b543)**
- **원인** : 쿠키 목록이 `null` 일 때를 삼항 연산자로 따로 처리해서 코드가 두 갈래로 나뉜다. 또 이름이 `apiKey` 이지만 값이 빈 쿠키를 만나면 그대로 빈 값을 쓴다.
- **작업**
  - 수정 : `Rq.getActor()` 의 쿠키 찾기
    - 이전 : `req.getCookies() == null ? "" : Arrays.stream(req.getCookies())...`
    - 이후 : `Arrays.stream(Optional.ofNullable(req.getCookies()).orElse(new Cookie[0]))...` + 값이 비어 있지 않은 쿠키만 고른다
- **설명**
  - 강사 저장소 052 커밋(52강)과 같다. 테스트를 바꾸지 않았고 모두 통과한다.
  - `Optional.ofNullable(...).orElse(new Cookie[0])` 은 `null` 을 빈 배열로 바꿔 주므로, 뒤의 스트림 코드는 쿠키가 없을 때도 그대로 돈다(결과는 `orElse("")`).
  - 실행 확인 : 로그인 쿠키만 담아 내 정보·글 작성 → `200`, `201` (030-2 와 같음)

### 031-2 쿠키 값 읽기를 메서드로 분리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/762dc8f8e5c440f62d4b141800b457e8aa916f9d)**
- **원인** : `getActor()` 안에 "이름으로 쿠키 값 찾기" 코드가 그대로 들어 있어, 인증 흐름(헤더 → 쿠키 → 회원 조회)이 한눈에 들어오지 않는다. 다른 쿠키를 읽을 때도 같은 코드를 또 써야 한다.
- **작업**
  - 추가 : `Rq.getCookieValue(name, defaultValue)` — 이름이 같고 값이 비어 있지 않은 첫 쿠키의 값, 없으면 `defaultValue`
  - 수정 : `Rq.getActor()` 의 쿠키 찾기
    - 이전 : 스트림 코드를 직접 작성
    - 이후 : `getCookieValue("apiKey", "")`
- **설명**
  - 강사 저장소 052-2 커밋(52강)과 같다. 테스트를 바꾸지 않았고 모두 통과한다.
  - 기본값을 받게 해 두면 부르는 쪽에서 `null` 을 신경 쓰지 않아도 된다.
  - 실행 확인 : 로그인 쿠키만 담아 내 정보·글 작성 → `200`, `201`

### 031-3 헤더 값 읽기를 메서드로 분리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6c791998cf82d9399c8b1d5a4e82f7c9fade9fec)**
- **원인** : 쿠키는 `getCookieValue` 로 읽는데 헤더는 `req.getHeader` 결과를 `null`·빈 문자열과 직접 비교한다. 헤더도 같은 모양의 메서드로 읽으면 `getActor()` 가 더 간단해진다.
- **작업**
  - 추가 : `Rq.getHeader(name, defaultValue)` — 헤더 값이 있고 비어 있지 않으면 그 값, 아니면 `defaultValue`
  - 수정 : `Rq.getActor()` 의 헤더 읽기
    - 이전 : `req.getHeader("Authorization")` + `headerAuthorization != null && !headerAuthorization.isBlank()`
    - 이후 : `getHeader("Authorization", "")` + `!headerAuthorization.isBlank()`
- **설명**
  - 강사 저장소 052-3 커밋(52강)과 같고, `Rq` 는 참조 052-3 의 `Rq` 와 똑같다. 테스트를 바꾸지 않았고 모두 통과한다(회원 8개, 회원 서비스 2개, 글 14개, 댓글 7개 — 31개).
  - 이제 `getActor()` 는 "헤더가 있으면 Bearer 형식 확인 후 키를 꺼내고, 없으면 쿠키에서 꺼낸다 → 비었으면 401-1 → 회원 조회, 없으면 401-3" 의 흐름만 남는다.
  - 실행 확인 (내 정보 API)
    - `Bearer <user2 키>` → `200` "유저2님의 정보입니다."
    - 접두어 없이 키만 → `401-2`, `Bearer wrong-api-key` → `401-3`, 인증 정보 없음 → `401-1`
    - 헤더 없이 쿠키 `apiKey=<user1 키>` → `200` "유저1님의 정보입니다."
    - 쿠키 `apiKey=<user2 키>` 로 user1 의 1번 글 수정 → `403-1` "1번 글 수정 권한이 없습니다."

### 032-1 샘플 회원 apiKey 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/73a5c721198b6f2fdb8fbde3dcdc66135e7c0804)**
- **원인** : 샘플 회원의 apiKey 가 실행할 때마다 바뀌는 무작위 UUID 라서, Postman 이나 OpenAPI 문서로 테스트할 때마다 로그인해서 키를 다시 받아야 한다. 개발 편의를 위해 샘플 회원 다섯 명은 apiKey 를 username 과 같게 하는 것을 먼저 테스트로 적는다(53강).
- **작업**
  - 추가 : `MemberServiceTest.t3`("개발·테스트 환경의 샘플 회원은 apiKey 가 username 과 같다") — system, admin, user1, user2, user3 의 apiKey 가 각자의 username 인지 검사
- **설명**
  - 실패 이유 : 샘플 회원도 가입할 때 받은 UUID 를 그대로 써서 `expected: "system" but was: "<UUID>"` 로 실패한다.
  - 강사 저장소 053 커밋(53강)에는 테스트가 없다.
  - `t1`(회원마다 apiKey 가 다르다)은 username 이 유니크하므로 바뀐 뒤에도 그대로 통과해야 한다.

### 032-2 샘플 회원 apiKey 를 username 과 같게

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f8a1c71c1158d793c75024547fb5cd67a93f3f04)**
- **원인** : 032-1 테스트가 샘플 회원 다섯 명의 apiKey 를 username 과 같게 하라고 요구한다.
- **작업**
  - 추가 : `Member.modifyApiKey(apiKey)`
  - 수정 : `BaseInitData.work1()` — 다섯 회원을 가입시킨 뒤 각자 `modifyApiKey(getUsername())`
- **설명**
  - 강사 저장소 053 커밋(53강)과 같다. 032-1 테스트가 통과하고 기존 테스트도 모두 통과한다.
  - `work1()` 은 `@Transactional` 이라 메서드가 끝날 때 바뀐 apiKey 가 더티 체킹으로 저장된다.
  - 참조처럼 쓰지 않는 `lombok.Setter` import 가 `Member` 에 들어갔다.
  - 실행 확인 : 로그인 없이 `Authorization: Bearer user2` 로 내 정보 → `200` "유저2님의 정보입니다." (로그인으로 받은 user1·user2 의 apiKey 도 5자)
  - 주의 : 운영 환경에서도 apiKey 를 username 으로 바꾸면 누구나 다른 사람인 척할 수 있다. 033 에서 운영 모드가 아닐 때만 바꾸게 한다.

### 033-1 운영 모드가 아닐 때만 샘플 apiKey 변경

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d2f5f1d9112f67793194c5f28b664d0c2e476427)**
- **원인** : 운영 환경에서도 샘플 회원의 apiKey 가 username 이 되면, username 만 알면 누구나 그 회원인 척할 수 있다. apiKey 를 username 으로 바꾸는 일은 운영 모드가 아닐 때만 해야 한다(54강).
- **작업**
  - 추가 : `AppConfig`(`com.back.global.app`) — 생성자로 `Environment` 를 받아 static 필드에 넣고, `isDev()`, `isTest()`, `isProd()`, `isNotProd()` static 메서드 제공
  - 수정 : `BaseInitData.work1()`
    - 이전 : `memberX.modifyApiKey(memberX.getUsername())`
    - 이후 : `if (AppConfig.isNotProd()) memberX.modifyApiKey(memberX.getUsername())`
- **설명**
  - 강사 저장소 054 커밋(54강)을 바탕으로 하되 두 가지를 바로잡았다. (결정 사항 15)
    - 참조는 admin~user3 의 원래 줄을 지우지 않고 if 줄만 더해서, 운영 모드에서도 네 회원의 apiKey 가 바뀐다. 이 저장소는 다섯 회원 모두 if 로만 바꾼다.
    - 참조의 `isTest()` 는 `!environment.matchesProfiles("test")` 로 반대다. `matchesProfiles("test")` 로 고쳤다.
  - static 필드는 롬복의 생성자 주입(`@RequiredArgsConstructor`)으로 채울 수 없어, 생성자를 직접 만들어 `AppConfig.environment = environment` 로 넣는다. 그러면 어디서든 `AppConfig.isNotProd()` 처럼 주입 없이 부를 수 있고, `environment.matchesProfiles("prod")` 보다 읽기 쉽다.
  - 운영 모드는 테스트로 띄우기 어려워 테스트를 따로 추가하지 않았다. 기존 테스트(테스트 모드에서 apiKey 가 username)는 그대로 통과한다.
  - 실행 확인 : `dev` 프로필로 띄우면 user2 로그인 응답의 apiKey 가 `user2`, `--spring.profiles.active=prod` 로 띄우면 `<UUID>`

### 033-2 환경 설정을 세터 주입으로 받기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/374c1ba0ea1f7ec0bca42e83307af3e5b1d64649)**
- **원인** : static 필드에 의존성을 넣는 방법은 생성자 말고 세터로도 할 수 있다(54강). 강의는 두 방법을 차례로 보여 준다.
- **작업**
  - 수정 : `AppConfig` 의 `Environment` 주입 방식
    - 이전 : 생성자 `AppConfig(Environment environment)`
    - 이후 : `@Autowired public void setEnvironment(Environment environment)`
- **설명**
  - 강사 저장소 054-2 커밋(54강)과 같다. 동작은 바뀌지 않아 테스트를 바꾸지 않았고 모두 통과한다.
  - 스프링은 빈을 만든 뒤 `@Autowired` 가 붙은 세터를 호출해 값을 넣는다. 세터 자체는 static 이 아닌 인스턴스 메서드여야 하고, 그 안에서 static 필드(`AppConfig.environment`)에 대입한다.
  - 실행 확인 : `dev` → apiKey `user2`, `prod` → `<UUID>` (033-1 과 같음)

### 034-1 로그아웃 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b633d5759f7999409d863a0a905595b55319767d)**
- **원인** : apiKey 쿠키는 HttpOnly 라서 브라우저의 자바스크립트로는 지울 수 없다. 오직 서버(백엔드)만 같은 이름의 쿠키를 만료시켜 지울 수 있으므로 로그아웃 API 가 필요하다(55강). 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t9`("로그아웃") — `DELETE /api/v1/members/logout` → 200, `200-1`, "로그아웃 되었습니다.", 응답의 `apiKey` 쿠키가 값 없음·`Max-Age=0`·`path=/`·HttpOnly
  - 수정 : `MockMvcRequestBuilders` 의 `get`, `post` 개별 import 를 `*` 로
- **설명**
  - 실패 이유 : 로그아웃 메서드가 없어 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 055 커밋(55강)의 테스트(참조 이름 `t6`)와 같다.
  - 브라우저는 `Max-Age=0` 인 쿠키를 받으면 같은 이름·경로의 쿠키를 지운다. 그래서 만들 때와 같은 `path=/` 로 보내야 한다.

### 034-2 로그아웃

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8b4bd7195e5742d7e277dacd28168ea48b59b98b)**
- **원인** : 034-1 테스트가 로그아웃 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.logout()` — `DELETE /api/v1/members/logout`, `rq.deleteCookie("apiKey")` 후 "로그아웃 되었습니다."
  - 추가 : `Rq.deleteCookie(name)` — 값이 빈 쿠키를 `path=/`, HttpOnly, `maxAge=0` 으로 응답에 추가
  - 삭제 : 회원 컨트롤러의 쓰이지 않던 `Cookie`, `HttpServletResponse` import
- **설명**
  - 강사 저장소 055-2 커밋(55강)과 같다. 034-1 테스트가 통과한다.
  - 로그아웃은 서버의 상태를 바꾸지 않는다. 브라우저에게 "이 쿠키를 지워라"라고 알리는 것뿐이므로, 앱처럼 apiKey 를 헤더로 보내는 클라이언트는 자기가 저장한 키를 직접 지워야 한다.
  - 실행 확인 (쿠키 저장소를 쓰는 curl)
    - user2 로그인 → `Set-Cookie: apiKey=user2; Path=/; HttpOnly`, 쿠키로 내 정보 → `200`
    - 로그아웃 → `Set-Cookie: apiKey=; Expires=Thu, 01 Jan 1970 00:00:10 GMT; Path=/; HttpOnly` (톰캣은 `Max-Age=0` 을 과거 만료 시각으로 적는다)
    - 로그아웃 뒤 내 정보 → `401-1` "로그인 후 이용해주세요."
  - 56강(OpenAPI 문서에서도 쿠키 덕분에 로그인·로그아웃이 된다)은 코드 변경이 없어 단계로 만들지 않았다.

### 035-1 OpenAPI 문서에 Bearer 인증 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/fe82ed59f63046b89820bfa0424ead57b9e35a3b)**
- **원인** : OpenAPI 문서(Swagger UI)에서 API 를 직접 호출할 때 `Authorization` 헤더를 넣을 방법이 없다. 쿠키를 쓰면 문서에서 로그인한 뒤 호출할 수는 있지만(56강), 앱처럼 헤더로 인증하는 경우도 문서에서 시험할 수 있어야 한다(57강).
- **작업**
  - 추가 : `SpringDocConfig` 에 `@SecurityScheme(name = "bearerAuth", type = HTTP, scheme = "bearer", bearerFormat = "JWT")`
- **설명**
  - 강사 저장소 057 커밋(57강)과 같다. 문서 설정만 바뀌어 테스트를 바꾸지 않았고 모두 통과한다.
  - `@SecurityScheme` 은 OpenAPI 문서에 "이 API 는 Bearer 토큰으로 인증한다"는 인증 방식을 등록한다. Swagger UI 에 Authorize 버튼이 생기고, 거기에 입력한 값이 `Authorization: Bearer <값>` 으로 붙는다.
  - 아직 각 API 가 이 인증 방식을 쓴다고 표시하지 않아, 입력한 값이 요청에 붙지 않는다. (035-2 에서 다룬다)
  - 실행 확인 : `/v3/api-docs/apiV1` 의 `components.securitySchemes` 에 `"bearerAuth":{"type":"http","scheme":"bearer","bearerFormat":"JWT"}` 가 생기고, API 별 `security` 항목은 아직 없다.

### 035-2 컨트롤러에 OpenAPI 인증 요구 적용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a13bc34728112bf64187dc1cadc5091b3a5bf7b1)**
- **원인** : 035-1 에서 인증 방식을 등록했지만, 각 API 가 그 방식을 쓴다고 표시하지 않아 Swagger UI 에서 입력한 값이 요청에 붙지 않는다.
- **작업**
  - 추가 : 회원·글·댓글 컨트롤러 클래스에 `@SecurityRequirement(name = "bearerAuth")`
- **설명**
  - 강사 저장소 057-2 커밋(57강)과 같다. 문서 설정만 바뀌어 테스트를 바꾸지 않았고 모두 통과한다.
  - 클래스에 붙이면 그 클래스의 모든 API 에 적용된다. 이제 Swagger UI 의 Authorize 에 apiKey(샘플 회원은 `user1` 등)를 넣으면 모든 요청에 `Authorization: Bearer <값>` 이 붙는다.
  - 실행 확인 : `/v3/api-docs/apiV1` 의 API 14개에 `"security":[{"bearerAuth":[]}]` 가 생긴다.
  - 58강(글 쓰기에서 인증이 처리되는 흐름 설명)은 코드 변경이 없어 단계로 만들지 않았다.

### 036 쿠키 삭제를 setCookie 로 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/248bc17778dc49140f7acfa05285460747e09319)**
- **원인** : `setCookie` 와 `deleteCookie` 가 쿠키를 만들고 경로·HttpOnly 를 설정하는 코드를 따로 갖고 있다. 둘의 차이는 "값이 있느냐, 없어서 지우느냐"뿐이다.
- **작업**
  - 수정 : `Rq.setCookie(name, value)` — `value` 가 `null` 이면 빈 문자열로 바꾸고, 값이 비어 있으면 `maxAge=0`(삭제)
  - 수정 : `Rq.deleteCookie(name)`
    - 이전 : 쿠키를 직접 만들어 `path=/`, HttpOnly, `maxAge=0` 설정
    - 이후 : `setCookie(name, null)`
- **설명**
  - 강사 저장소 059 커밋(59강)과 같다. 동작은 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않았고 모두 통과한다.
  - 쿠키 설정(경로, HttpOnly)이 한곳에만 있으니, 앞으로 설정이 바뀌어도 만들 때와 지울 때가 어긋나지 않는다. 경로가 다르면 브라우저가 다른 쿠키로 보고 지우지 않는다.
  - 만료 시간을 정하지 않은 로그인 쿠키는 세션 쿠키라 브라우저를 완전히 닫으면 사라진다. `Max-Age` 나 `Expires` 를 주면 그때까지 남는 영구 쿠키가 된다(59강).
  - 실행 확인 : 로그인 → 쿠키로 내 정보 `200` → 로그아웃(`Set-Cookie: apiKey=; Expires=...1970...`) → 내 정보 `401-1` (034-2 와 같음)
  - 60~63강(액세스 토큰과 JWT 설명, apiKey 방식은 요청마다 DB 조회가 필요함)은 코드 변경이 없어 단계로 만들지 않았다.

### 037-1 AuthTokenService 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7d17eb73a02d36d8e53145201234a5f62f717ccd)**
- **원인** : apiKey 로 인증하면 요청마다 `SELECT * FROM member WHERE api_key = ?` 를 실행해야 한다(61·62강). 서버가 시크릿 키만으로 위조 여부를 확인할 수 있는 JWT 액세스 토큰을 도입하기로 하고(63강), 토큰을 다룰 `AuthTokenService` 가 있어야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 추가 : `AuthTokenServiceTest.t1`("authTokenService 서비스가 존재한다.") — `AuthTokenService` 빈이 주입되는지 검사
- **설명**
  - 실패 이유 : `AuthTokenService` 클래스가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 064 커밋(64강)의 테스트와 같다.
  - apiKey 는 앞으로 리프레시 토큰(액세스 토큰을 다시 받을 때 쓰는 오래가는 키)으로 쓰고, 짧게 쓰는 액세스 토큰은 JWT 로 만든다(60강).

### 037-2 jjwt 라이브러리와 AuthTokenService 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f8e0c08cc00dab072e9faea6e1ac3d97f47cd4cb)**
- **원인** : 037-1 테스트가 `AuthTokenService` 빈을 요구한다. JWT 를 만들고 검사하려면 라이브러리도 필요하다.
- **작업**
  - 추가 : `build.gradle.kts` 에 jjwt 0.13.0 — `jjwt-api`(implementation), `jjwt-impl`·`jjwt-jackson`(runtimeOnly)
  - 추가 : 빈 `AuthTokenService`(`@Service`)
- **설명**
  - 강사 저장소 064 커밋(64강)과 같다. 037-1 테스트가 통과한다.
  - 코드는 `jjwt-api` 의 인터페이스만 쓰고, 실제 구현(`jjwt-impl`)과 JSON 직렬화(`jjwt-jackson`)는 실행할 때만 필요해 `runtimeOnly` 로 둔다.
  - JWT 를 만들려면 서명 키(시크릿 키), 서명 알고리즘, 담을 내용(클레임), 생성 시각(`iat`), 만료 시각(`exp`)이 필요하다(64강).
  - 확인 : `runtimeClasspath` 에 jjwt-api·impl·jackson 0.13.0 이 들어간다.

### 038 jjwt 로 JWT 생성 학습 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9428a547d13983a2973dfc8acce4e9938f36f532)**
- **원인** : 우리 코드로 JWT 를 만들기 전에, jjwt 라이브러리를 어떻게 쓰는지 테스트 코드로 익힌다(65강).
- **작업**
  - 추가 : `AuthTokenServiceTest.t2`("jjwt 최신 방식으로 JWT 생성, {name="Paul", age=23}") — 시크릿 키 문자열로 `Keys.hmacShaKeyFor` 키를 만들고, `Jwts.builder()` 에 내용(`claims`)·생성 시각(`issuedAt`)·만료 시각(1년 뒤)·서명(`signWith`)을 넣어 `compact()` 로 JWT 문자열을 만든다
- **설명**
  - 강사 저장소 065 커밋(65강)과 같다. 우리 코드가 아니라 라이브러리 사용법을 확인하는 학습 테스트라 처음부터 통과하므로 (실패) 커밋 없이 한 커밋으로 했다. (결정 사항 14)
  - JWT 는 `헤더.내용.서명` 세 부분을 Base64URL 로 이어 붙인 문자열이다. 테스트가 출력한 JWT 를 시크릿 키 없이 Base64 로 풀어 보니 헤더는 `{"alg":"HS512"}`, 내용은 `{"age":23,"name":"Paul","iat":...,"exp":...}` 였다.
    - 즉 JWT 는 암호화가 아니라 인코딩이다. 누구나 내용을 볼 수 있으므로 비밀번호 같은 민감한 정보를 넣으면 안 된다(65강).
    - 서명은 시크릿 키가 있어야 만들 수 있어서, 내용을 바꾸면 서명이 맞지 않게 되어 위조를 알아챌 수 있다.
  - 알고리즘을 따로 정하지 않으면 jjwt 가 키 길이에 맞는 HMAC-SHA 를 고른다. 이 시크릿 키는 72바이트라 HS512 가 쓰였다.

### 039-1 JWT 생성 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/45a76ad1338f145a52444c8a73feea783b019297)**
- **원인** : 038 처럼 JWT 를 만들 때마다 키 생성, 시각 계산, 빌더 호출을 반복하기는 번거롭다. 시크릿 키·만료 시간(초)·내용만 주면 JWT 문자열을 돌려주는 유틸 함수를 테스트로 먼저 적는다(66강).
- **작업**
  - 추가 : `AuthTokenServiceTest.t3`("Ut.jwt.toString 를 통해서 JWT 생성, {name="Paul", age=23}") — `Ut.jwt.toString(secret, expireSeconds, Map.of("name", "Paul", "age", 23))` 가 빈 문자열이 아닌 JWT 를 돌려주는지 검사
  - 수정 : 시크릿 키와 만료 시간(1년, 초 단위)을 테스트 클래스 필드 `secret`, `expireSeconds` 로 빼고 `t2` 도 이 필드를 쓰게 함
- **설명**
  - 실패 이유 : `com.back.standard.util` 패키지(`Ut`)가 없어 테스트 컴파일이 실패한다. (`package com.back.standard.util does not exist`)
  - 강사 저장소 066 커밋(66강)의 테스트 변경과 같다.
  - `AuthTokenService` 는 jjwt 를 직접 쓰지 않고 `Ut.jwt` 유틸을 쓰고, `Ut.jwt` 가 jjwt 를 쓰도록 설계한다(65강). 라이브러리 사용 코드가 유틸 한곳에 모인다.

### 039-2 JWT 생성 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0e93f8da16c562fd2798a33593e7816ed1688136)**
- **원인** : 039-1 테스트가 `Ut.jwt.toString(secret, expireSeconds, body)` 를 요구한다.
- **작업**
  - 추가 : `Ut`(`com.back.standard.util`)와 중첩 클래스 `Ut.jwt` — `toString(secret, expireSeconds, body)` : `body` 의 항목을 클레임으로 담고, 지금 시각을 `iat`, 지금 + `expireSeconds` 초를 `exp` 로 하여 `secret` 으로 서명한 JWT 문자열을 돌려준다
- **설명**
  - 강사 저장소 066 커밋(66강)과 같다. 039-1 테스트가 통과한다.
  - `Ut.jwt.toString(...)` 처럼 소문자 중첩 클래스로 "유틸 안의 jwt 묶음"을 나타낸다. 어디서든 import 하나로 쓸 수 있는 순수 함수라 빈이 아닌 static 메서드로 둔다.
  - `standard` 패키지는 이 프로젝트의 업무(회원·글)와 상관없이 다른 프로젝트에서도 쓸 수 있는 코드를 두는 곳이다.
  - 실행 확인 : 테스트가 출력한 두 JWT(t2, t3)의 내용을 풀어 보면 둘 다 `{"name":"Paul","age":23,"iat":...,"exp":...}` 이다.

### 040-1 액세스 토큰 생성 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bfe0bce74ba20ffbad6087fa3d551654b2f3559a)**
- **원인** : 액세스 토큰에는 "누구인지"를 알 수 있는 회원 정보가 들어 있어야, 요청을 받을 때 DB 를 조회하지 않고도 요청자를 알 수 있다(67강). 회원으로 액세스 토큰을 만드는 기능을 먼저 테스트로 적는다.
- **작업**
  - 추가 : `AuthTokenServiceTest.t4`("authTokenService.genAccessToken(member);") — user1 로 `authTokenService.genAccessToken(member)` 를 부르면 빈 문자열이 아닌 토큰을 돌려주는지 검사
  - 추가 : 테스트에 `MemberService` 주입
- **설명**
  - 실패 이유 : `AuthTokenService.genAccessToken` 이 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 068 커밋(68강)의 테스트 변경과 같다.
  - 67강 비교 : apiKey 방식은 글 작성 한 번에 SQL 이 두 번(회원 SELECT, 글 INSERT) 실행되지만, 회원 정보가 담긴 액세스 토큰을 쓰면 INSERT 한 번이면 된다.

### 040-2 액세스 토큰 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3966c2d06c61b38a0a80f871ff79a9d57f8a9277)**
- **원인** : 040-1 테스트가 `AuthTokenService.genAccessToken(member)` 를 요구한다.
- **작업**
  - 추가 : `AuthTokenService.genAccessToken(member)` — 회원의 `id`, `username` 을 내용으로 담아 `Ut.jwt.toString` 으로 JWT 를 만든다(시크릿 키 문자열, 만료 1년을 코드에 직접 적음)
- **설명**
  - 강사 저장소 068 커밋(68강)과 같다. 040-1 테스트가 통과한다.
  - 액세스 토큰은 보통 사용자 인증 정보를 담은 토큰을 말하고, 보통 JWT 로 만든다(68강).
  - 시크릿 키와 만료 시간이 코드에 박혀 있다. 044 에서 필드로, 045 에서 설정 파일로 옮긴다.
  - 실행 확인 : 테스트가 출력한 user1 의 액세스 토큰 내용을 풀면 `{"username":"user1","id":3,"iat":...,"exp":...}` 이다.

### 041 JWT 검증·payload 추출 학습 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b9c9557b4d13de7c6a019a9ba29a5b688d860206)**
- **원인** : JWT 를 받는 쪽은 서명이 맞는지(위조·만료가 아닌지) 확인하고 내용(payload)을 꺼내야 한다. 유틸로 만들기 전에 jjwt 로 어떻게 하는지 학습 테스트로 익힌다(69강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t2` — 만든 JWT 를 `Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(jwt).getPayload()` 로 검증하며 읽고, 꺼낸 내용에 처음 넣은 `{name="Paul", age=23}` 이 모두 들어 있는지 검사
- **설명**
  - 강사 저장소 069 커밋(69강)과 같다. 라이브러리 사용법을 확인하는 학습 테스트라 처음부터 통과하므로 (실패) 커밋 없이 한 커밋으로 했다. (결정 사항 14)
  - `parseSignedClaims` 는 서명이 시크릿 키와 맞지 않거나 만료됐으면 예외를 던지고, 맞으면 내용(`Claims`)을 돌려준다. 즉 "검증"과 "내용 꺼내기"가 한 번에 된다.
  - 꺼낸 내용에는 넣은 값 외에 `iat`, `exp` 도 들어 있으므로 `isEqualTo` 가 아니라 `containsAllEntriesOf` 로 비교한다.

### 042-1 JWT 유효성 검사 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dff564835ab0a214681f3ec6cf66679e04b28921)**
- **원인** : 041 에서 익힌 JWT 검증을 매번 파서 빌더로 쓰지 않도록, "이 시크릿 키로 서명된 유효한 JWT 인가"만 알려 주는 유틸 함수를 테스트로 먼저 적는다(70강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t3` — `Ut.jwt.toString` 으로 만든 JWT 를 `Ut.jwt.isValid(secret, jwt)` 가 `true` 로 판단하는지 검사
- **설명**
  - 실패 이유 : `Ut.jwt.isValid` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 070 커밋(70강)의 테스트 변경과 같다.

### 042-2 JWT 유효성 검사 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/06b2782b413a0952b0cac0fe2e59cb6a22f3f6ee)**
- **원인** : 042-1 테스트가 `Ut.jwt.isValid(secret, jwtStr)` 를 요구한다.
- **작업**
  - 추가 : `Ut.jwt.isValid(secret, jwtStr)` — 시크릿 키로 `parseSignedClaims` 를 시도해 예외가 없으면 `true`, 예외(서명 불일치, 만료, 형식 오류 등)가 나면 `false`
- **설명**
  - 강사 저장소 070 커밋(70강)과 같다. 042-1 테스트가 통과한다.
  - 서명 검증은 시크릿 키만 있으면 되고 DB 를 볼 필요가 없다. 위조지폐를 한국은행 DB 에서 일련번호로 조회(apiKey 방식)하지 않고, 지폐 자체를 살펴 진위를 가리는(액세스 토큰 방식) 것과 같다(63강).
  - 어떤 이유로든 실패하면 `false` 로 바꿔, 부르는 쪽이 jjwt 의 예외 종류를 몰라도 되게 한다.

### 043-1 JWT payload 추출 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b3456ab32aa55af7ad46edc0726158a53fc3c56b)**
- **원인** : 유효한지 아는 것만으로는 부족하고, 토큰에 담긴 내용(누구인지)을 꺼내야 한다. JWT 에서 내용을 `Map` 으로 꺼내는 유틸 함수를 테스트로 먼저 적는다(71강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t3` — 넣은 내용을 변수 `payload` 로 두고, `Ut.jwt.payload(secret, jwt)` 로 꺼낸 `Map` 에 그 내용이 모두 들어 있는지 검사
- **설명**
  - 실패 이유 : `Ut.jwt.payload` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 071 커밋(71강)의 테스트 변경과 같다.

### 043-2 JWT payload 추출 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e61ccd80f0caabc56068e3aa9694f6cf46aa0e00)**
- **원인** : 043-1 테스트가 `Ut.jwt.payload(secret, jwtStr)` 를 요구한다.
- **작업**
  - 추가 : `Ut.jwt.payload(secret, jwtStr)` — 서명을 검증하며 내용을 읽어 `LinkedHashMap` 으로 돌려주고, 유효하지 않으면 `null`
- **설명**
  - 강사 저장소 071 커밋(71강)과 같다. 043-1 테스트가 통과한다.
  - `parseSignedClaims` 가 검증과 내용 읽기를 함께 하므로, 위조·만료된 토큰에서는 내용을 꺼낼 수 없다. 유효하지 않을 때 예외 대신 `null` 을 돌려줘 부르는 쪽이 "인증 정보 없음"으로 다루기 쉽게 한다.
  - jjwt 의 `Claims` 를 그대로 내보내지 않고 일반 `Map` 으로 바꿔, 유틸을 쓰는 쪽이 jjwt 를 몰라도 되게 한다.

### 044-1 액세스 토큰 payload 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d07774dc62c425311dd14960f363c15f3676e7f8)**
- **원인** : 액세스 토큰을 받으면 "몇 번 회원, 어떤 username"인지를 꺼내야 한다. 시크릿 키는 `AuthTokenService` 안에서만 알면 되므로, 토큰만 주면 회원 정보를 돌려주는 메서드를 테스트로 먼저 적는다(72강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t4` — user1 의 액세스 토큰을 `authTokenService.payload(accessToken)` 으로 풀면 `id`, `username` 이 user1 과 같은지 검사
- **설명**
  - 실패 이유 : `AuthTokenService.payload` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 072 커밋(72강)의 테스트 변경과 같다.

### 044-2 액세스 토큰 payload 추출

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c2232a04696f246aac3172745c4e39f2d0ac6386)**
- **원인** : 044-1 테스트가 `AuthTokenService.payload(accessToken)` 을 요구한다.
- **작업**
  - 추가 : `AuthTokenService.payload(accessToken)` — `Ut.jwt.payload` 로 내용을 꺼내 `id`(int), `username`(String)만 담은 `Map` 을 돌려주고, 유효하지 않으면 `null`
  - 수정 : 시크릿 키와 만료 시간
    - 이전 : `genAccessToken` 안에 직접 적은 값
    - 이후 : 필드 `secret`, `expireSeconds` — 토큰을 만들 때와 읽을 때 같은 값을 써야 하므로 한곳에 둔다
- **설명**
  - 강사 저장소 072 커밋(72강)과 같다. 044-1 테스트가 통과한다.
  - 토큰에 다른 값이 더 들어 있어도(`iat`, `exp` 등) 회원을 알아보는 데 필요한 `id`, `username` 만 골라 돌려준다.
  - `genAccessToken` 은 `long id` 를 넣지만, JSON 으로 풀 때 작은 숫자는 `Integer` 로 읽혀서 `(int)` 로 바꿀 수 있다.

### 045 JWT 시크릿 키와 만료 시간을 설정 파일로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a727ff126f8917501a29f8a6fa216606c2c14397)**
- **원인** : JWT 시크릿 키와 액세스 토큰 만료 시간이 코드(서비스와 테스트 두 곳)에 직접 적혀 있다. 환경마다 바꾸기 어렵고 두 곳이 어긋날 수 있다(73강).
- **작업**
  - 추가 : `application.yaml` 에 `custom.jwt.secretKey`, `custom.accessToken.expirationSeconds: "#{60*20}"`
  - 수정 : `AuthTokenService`, `AuthTokenServiceTest` 의 `secret`, `expireSeconds`
    - 이전 : 코드에 적은 문자열과 1년(초)
    - 이후 : `@Value("${custom.jwt.secretKey}")`, `@Value("${custom.accessToken.expirationSeconds}")`
- **설명**
  - 강사 저장소 073 커밋(73강)과 같다. 테스트의 기대값은 바꾸지 않았고 모두 통과한다.
  - 만료 시간은 `#{60*20}`(SpEL 계산식)로 20분이다. 액세스 토큰은 폐기할 수 없으므로(JWT 특성) 짧게 쓰고, 만료되면 apiKey(리프레시 토큰)로 다시 받는다(60강).
  - 테스트도 같은 설정 값을 읽으므로, 서비스가 만든 토큰을 테스트가 같은 키로 검증할 수 있다.
  - 이 저장소의 시크릿 키는 강의용 예시 값이다. 실제 서비스라면 공개 저장소에 두지 않고 환경 변수 등으로 넣어야 한다.
  - 실행 확인 : 테스트가 출력한 user1 액세스 토큰 → 헤더 `{"alg":"HS512"}`, 내용 `{"username":"user1","id":3,...}`, `exp - iat = 1200` 초

### 046-1 로그인 액세스 토큰 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ab6fd34d16ee1fd90babcf7128c48b356f56873e)**
- **원인** : 액세스 토큰을 만드는 기능은 생겼지만 클라이언트가 받을 방법이 없다. 로그인하면 apiKey 와 함께 액세스 토큰도 응답 본문과 쿠키로 내려 주고, 로그아웃하면 두 쿠키를 모두 지우도록 테스트를 먼저 바꾼다(74강).
- **작업**
  - 수정 : 로그인 테스트(`t3`) — 응답의 `data.accessToken` 이 비어 있지 않고, `accessToken` 쿠키가 값이 있고 `path=/`·HttpOnly 인지 검사
  - 수정 : 로그아웃 테스트(`t9`) — `accessToken` 쿠키도 값 없음·`Max-Age=0`·`path=/`·HttpOnly 인지 검사
- **설명**
  - 실패 이유 : 로그인은 `No value at JSON path "$.data.accessToken"`, 로그아웃은 `accessToken` 쿠키가 없어 `NullPointerException: ... "accessTokenCookie" is null` 로 실패한다.
  - 강사 저장소 074 커밋(74강)의 테스트 변경과 같고, 한 줄을 바로잡았다. 참조는 로그인 테스트에서 accessToken 쿠키의 HttpOnly 를 확인한다면서 `apiKeyCookie.isHttpOnly()` 를 검사한다. 이 저장소는 `accessTokenCookie.isHttpOnly()` 를 검사한다. (결정 사항 15)
  - apiKey 는 앞으로도 계속 쓴다(74강). 짧게 쓰는 액세스 토큰이 만료되면 apiKey 로 다시 인증한다.

### 046-2 로그인 때 액세스 토큰 발급

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d34dd7f0f1512f43f9347f3a629776299b9374a3)**
- **원인** : 046-1 테스트가 로그인 응답에 액세스 토큰(본문·쿠키)을, 로그아웃에 액세스 토큰 쿠키 삭제를 요구한다.
- **작업**
  - 수정 : `MemberLoginResBody`
    - 이전 : `(item, apiKey)`
    - 이후 : `(item, apiKey, accessToken)`
  - 수정 : `ApiV1MemberController.login` — `memberService.genAccessToken(member)` 로 토큰을 만들어 `accessToken` 쿠키와 응답 본문에 담는다
  - 수정 : `ApiV1MemberController.logout` — `accessToken` 쿠키도 삭제
  - 추가 : `MemberService.genAccessToken(member)` — `AuthTokenService` 에 맡긴다
  - 수정 : `AuthTokenService.genAccessToken`, `payload` 의 `public` 제거(같은 패키지에서만 쓸 수 있음)
- **설명**
  - 강사 저장소 074-2 커밋(74강)과 같다. 046-1 테스트가 통과한다.
  - `AuthTokenService` 를 밖에 드러내지 않고 이미 널리 쓰이는 `MemberService` 를 통해서만 쓰게 한다. 다른 클래스가 `AuthTokenService` 의 존재를 몰라도 되어 전체 구조가 단순해진다. 그렇다고 기능을 모두 `MemberService` 로 옮기면 클래스가 너무 커져 단일 책임 원칙에 어긋나므로, 구현은 `AuthTokenService` 에 두고 `MemberService` 가 위임한다(75강 설명).
  - `AuthTokenServiceTest` 는 같은 패키지라 `public` 을 빼도 그대로 부를 수 있다.
  - 실행 확인 : user2 로그인 → `Set-Cookie: apiKey=user2` 와 `Set-Cookie: accessToken=<JWT>`(둘 다 `Path=/; HttpOnly`), 본문에 `"accessToken":"<JWT>"`. 로그아웃 → 두 쿠키 모두 만료.
  - 아직 인증(`Rq.getActor`)은 apiKey 만 쓴다. 047 에서 액세스 토큰을 먼저 쓰게 한다.

### 047-1 액세스 토큰 우선 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d91dd3de6aac1adda4c1a3df3e3bed30058d2be6)**
- **원인** : 로그인으로 액세스 토큰을 받아도, 인증할 때는 여전히 apiKey 로 회원을 조회한다. 액세스 토큰이 있고 유효하면 그것을 먼저 쓰고, 없거나 유효하지 않으면 apiKey 로 인증하도록 테스트를 먼저 적는다(75강). apiKey 는 필수, 액세스 토큰은 선택이다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t10` 헤더 `Authorization: Bearer wrong-api-key <user1 액세스 토큰>` → 200, user1 의 정보 (헤더에는 `Bearer apiKey accessToken` 순서로 공백으로 나눠 담는다)
    - `t11` 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` → 200, user1 의 정보
    - `t12` 헤더 `Authorization: Bearer user1 wrong-access-token` → 액세스 토큰이 유효하지 않으므로 apiKey 로 인증해 200, user1 의 정보
- **설명**
  - 실패 이유 : 지금 `Rq` 는 `Bearer ` 뒤 전체를 apiKey 로 보고(`"wrong-api-key <토큰>"`, `"user1 wrong-access-token"`), 쿠키에서도 apiKey 만 읽으므로 세 테스트 모두 `Status expected:<200> but was:<401>`(`401-3`)로 실패한다.
  - 강사 저장소 075 커밋(75강)에는 테스트가 없다. 75강의 동작(액세스 토큰 우선, 실패하면 apiKey)을 이 테스트로 확인한다.
  - `t10`, `t11` 은 일부러 틀린 apiKey 를 함께 보내, 정말 액세스 토큰으로 인증됐는지 확인한다.

### 047-2 액세스 토큰 우선 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/89111ecabc20f254429edc267dd61893d5e1f061)**
- **원인** : 047-1 테스트가 액세스 토큰을 먼저 쓰고, 없거나 유효하지 않으면 apiKey 로 인증하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : 헤더 `Bearer ` 뒤 전체(또는 `apiKey` 쿠키)를 apiKey 로 보고 회원 조회
    - 이후 : 헤더를 공백으로 세 조각(`Bearer`, apiKey, accessToken)까지 나누고, 헤더가 없으면 `apiKey`·`accessToken` 쿠키를 읽는다. apiKey 가 비면 `401-1`. 액세스 토큰이 있고 `payload` 가 유효하면 그 `id` 로 회원을 찾고, 아니면 apiKey 로 찾는다(없으면 `401-3`)
  - 추가 : `MemberService.payload(accessToken)` — `AuthTokenService` 에 맡김, `MemberService.findById(id)`
- **설명**
  - 강사 저장소 075 커밋(75강)과 같고, 이 단계의 `Rq` 는 참조 075 의 `Rq` 와 똑같다. 047-1 테스트를 포함해 모든 테스트(40개)가 통과한다.
  - apiKey 는 필수, 액세스 토큰은 선택이다. 액세스 토큰이 만료되거나 위조되면 `payload` 가 `null` 이므로 자연스럽게 apiKey 인증으로 넘어간다.
  - 아직은 토큰의 `id` 로 `findById` 를 해서 DB 조회가 그대로 있다(참조 주석 "임시코드"). 토큰의 정보만으로 회원 객체를 만들어 DB 조회를 없애는 것은 다음 강의에서 한다.
  - 실행 확인 (user2 로그인으로 받은 액세스 토큰 `<AT>`, 내 정보 API)
    - `Bearer user2` → `200` (apiKey 만)
    - `Bearer wrong-api-key <AT>` → `200` 유저2 (토큰 우선)
    - `Bearer user2 wrong-access-token` → `200` 유저2 (토큰이 틀려 apiKey 로)
    - `Bearer wrong-api-key wrong-access-token` → `401-3`
    - 쿠키 `apiKey=wrong; accessToken=<AT>` → `200` 유저2

### 048 글 작성 액세스 토큰 인증 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4be5b6ef0710cb72b01821c03d114a8ef4a606a4)**
- **원인** : 047 에서 내 정보 API 로 확인한 "액세스 토큰 우선" 인증이 글 작성처럼 데이터를 바꾸는 API 에서도 똑같이 되는지 테스트로 확인해 둔다(81강).
- **작업**
  - 추가 : 글 작성 테스트 `t15`("글 쓰기, with wrong apiKey, with valid accessToken") — 헤더 `Bearer wrong-api-key <user1 액세스 토큰>` 으로 글 작성 → 201
  - 추가 : 글 작성 테스트 `t16`("글 쓰기, with wrong apiKey cookie, with valid accessToken cookie") — 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` 으로 글 작성 → 201
- **설명**
  - 강사 저장소 081 커밋(81강)의 테스트와 같다. 참조 이름은 `t14`, `t15` 인데 이 저장소에는 `t14`(Bearer 형식 아님)가 이미 있어 `t15`, `t16` 으로 붙였다.
  - 047-2 에서 이미 되는 동작이라 처음부터 통과하므로 (실패) 커밋 없이 한 커밋으로 했다. (결정 사항 16)
  - apiKey 가 틀려도 액세스 토큰이 맞으면 요청은 성공한다. 76~80강 정리 : 액세스 토큰은 DB 없이 시크릿 키로 검증하므로 빠르지만 폐기할 수 없어 만료를 짧게 하고, 만료되면 apiKey(리프레시 토큰)로 다시 받는다.

### 049-1 액세스 토큰으로 회원 객체 직접 생성 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b4b78ef37c8f66296ec9614152c0656da624723a)**
- **원인** : 액세스 토큰으로 인증해도 `Rq` 가 토큰의 id 로 `findById` 를 해서, "DB 조회 없는 빠른 인증"이라는 액세스 토큰의 장점을 살리지 못한다(82강). 토큰은 시크릿 키로 검증되므로 그 안의 id·username 은 믿을 수 있다(76강). 그 값으로 회원 객체를 직접 만든다(84강).
- **작업**
  - 추가 : `Member(int id, String username)` 생성자
  - 수정 : `BaseEntity.id` 를 `private` → `protected` (자식 생성자에서 id 를 넣기 위해)
  - 수정 : `Rq.getActor()` 의 액세스 토큰 처리
    - 이전 : `memberService.findById(id)`
    - 이후 : `new Member(id, username)`
  - 삭제 : `Member` 의 쓰이지 않던 `lombok.Setter` import
- **설명**
  - 강사 저장소 084 커밋(84강)과 같다.
  - 실패 이유 : 토큰으로 만든 회원 객체에는 이름·날짜가 없다. 그래서 047-1 에서 넣은 "액세스 토큰으로 내 정보" 테스트 `t10`, `t11` 이 `JSON path "$.data.name" expected:<유저1> but was:<null>` 로 실패한다. 참조에는 이 테스트가 없어 드러나지 않는다. 강의는 이 문제를 85~87강에서 다루므로 참조 순서대로 진행하고, 토큰에 이름을 넣는 051-3 에서 다시 통과한다. (결정 사항 16)
  - 이렇게 만든 `Member` 는 JPA 가 관리하지 않는 객체다. 글을 쓸 때 작성자로 넣으면 id 만 외래 키로 저장되므로 저장 자체는 문제없다.
  - 실행 확인 (user2 로그인으로 받은 액세스 토큰, `Bearer wrong-api-key <토큰>`, SQL 로그의 member 조회 수)
    - 내 정보 → `200` 이지만 `"msg":"null님의 정보입니다."`, `"name":null`, 날짜 `null` / member 조회 0번
    - 글 작성 → `201`, `"authorId":4,"authorName":null` / member 조회 0번
    - 비교 : apiKey 만(`Bearer user2`) → 이름 정상 / member 조회 1번
  - 83강(트랜잭션이 중첩되면 가장 바깥 트랜잭션만 작동, 영속성 컨텍스트는 트랜잭션과 함께 생기고 사라짐)은 코드 변경이 없어 단계로 만들지 않았다.

### 049-2 회원 id 설정을 setId 로 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/29c5085423ef63c0ea68d113bdeb755219325729)**
- **원인** : 049-1 에서 `BaseEntity.id` 를 `protected` 로 열어 자식 클래스가 부모의 필드를 직접 건드린다. 부모의 필드는 부모가 관리하고, 자식은 정해진 메서드로만 바꾸게 하는 편이 낫다(84강).
- **작업**
  - 수정 : `BaseEntity.id`
    - 이전 : `protected int id`
    - 이후 : `private int id` + `@Setter(PROTECTED)` — 같은 패키지와 자식 클래스만 쓸 수 있는 `setId`
  - 수정 : `Member(int id, String username)` 에서 `this.id = id` → `setId(id)`
- **설명**
  - 강사 저장소 084-2 커밋(84강)과 같다. 동작은 바뀌지 않는 리팩터링이다.
  - 실패 이유 : 049-1 과 같다. `t10`, `t11` 이 이름 `null` 로 실패한다(051-3 에서 통과). 나머지 테스트는 모두 통과한다.
  - `setId` 를 `public` 으로 열지 않아 아무 곳에서나 id 를 바꿀 수 없다.

### 050-1 액세스 토큰 글 작성 작성자 이름 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e1b94ebb62736892a6df6791f82b52f26a265895)**
- **원인** : 049-1 부터 액세스 토큰으로 글을 쓰면 응답의 작성자 이름이 `null` 이다(토큰으로 만든 회원 객체에 이름이 없음). 응답에 작성자 이름이 제대로 나와야 한다는 것을 테스트로 적는다(85강).
- **작업**
  - 수정 : 액세스 토큰 글 작성 테스트(`t15`, `t16`) — 응답의 `authorId`, `authorName` 이 user1 의 id·이름인지 검사
- **설명**
  - 실패 이유 : 두 테스트가 `JSON path "$.data.authorName" expected:<유저1> but was:<null>` 로 실패한다. (049-1 부터 실패 중인 `t10`, `t11` 도 그대로 실패)
  - 강사 저장소 085 커밋(85강)에는 테스트가 없다. 85강이 고치는 문제를 이 테스트로 확인한다.

### 050-2 글 작성 때 작성자 회원 조회 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0d9e177a093efc1bf8d87bd490a042327283af1b)**
- **원인** : 050-1 테스트가 액세스 토큰으로 글을 써도 응답에 작성자 이름을 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write` 의 작성자
    - 이전 : `rq.getActor()` (토큰으로 만든 회원 객체, 이름 없음)
    - 이후 : `memberService.findById(rq.getActor().getId()).get()` (DB 의 회원)
  - 추가 : 글 컨트롤러에 `MemberService` 주입
- **설명**
  - 강사 저장소 085 커밋(85강)과 같다. 050-1 테스트(`t15`, `t16`)가 통과한다.
  - 실패 이유 : 내 정보 API 는 아직 토큰으로 만든 회원 객체를 그대로 쓰므로 `t10`, `t11` 은 여전히 이름 `null` 로 실패한다(051-3 에서 통과).
  - 글 작성 응답에 작성자 이름을 넣으려고 결국 회원을 한 번 조회하게 됐다. 86강은 이름을 토큰에 넣어 이 조회도 없앤다.
  - 실행 확인 (user2 의 액세스 토큰, `Bearer wrong-api-key <토큰>`) : 글 작성 → `"authorName":"유저2"` / member 조회 1번. 내 정보는 아직 이름 `null` / 조회 0번.

### 051-1 액세스 토큰 이름 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/578eca4fd6bc16bc0f4a24cfd46cc705183fe9ec)**
- **원인** : 이름은 응답마다 자주 쓰이는데 토큰에 없어서, 이름이 필요할 때마다 회원을 조회해야 한다. 클레임이 늘어나는 것이 좋지는 않지만(토큰이 커지고 쿠키는 모든 요청에 붙는다, 85강) 이름까지는 넣는 편이 가성비가 좋다(86강). 토큰에서 이름도 꺼낼 수 있어야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 수정 : `AuthTokenServiceTest.t4` — `authTokenService.payload(accessToken)` 결과에 `id`, `username` 과 함께 `name` 도 들어 있는지 검사
- **설명**
  - 실패 이유 : 토큰에 이름이 없어 `Expecting map: {"id"=3, "username"="user1"} to contain entries: ["name"="유저1", ...]` 로 실패한다. (049-1 부터 실패 중인 `t10`, `t11` 도 그대로 실패)
  - 강사 저장소 086 커밋(86강)의 테스트 변경과 같다.

### 051-2 액세스 토큰에 이름 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/324be95e526c0dafe832b1d3bf6676d1e48ebe5e)**
- **원인** : 051-1 테스트가 액세스 토큰에 이름을 요구한다.
- **작업**
  - 수정 : `AuthTokenService.genAccessToken` — 내용에 `name` 추가
  - 수정 : `AuthTokenService.payload` — `id`, `username` 과 함께 `name` 도 돌려줌
- **설명**
  - 강사 저장소 086-2 커밋(86강)과 같다. 051-1 테스트가 통과한다.
  - 실패 이유 : `Rq` 는 아직 토큰의 이름을 쓰지 않고 `new Member(id, username)` 로 만들어 `t10`, `t11` 이 이름 `null` 로 실패한다(051-3 에서 통과).
  - 실행 확인 : 테스트가 출력한 user1 의 액세스 토큰 내용 → `{"username":"user1","id":3,"name":"유저1","iat":...,"exp":...}`

### 051-3 토큰의 이름으로 회원 객체 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8aa9de9a92e7e6624c65576f35db118a9960c7b2)**
- **원인** : 이제 액세스 토큰에 이름이 있으니, 토큰으로 회원 객체를 만들 때 이름도 넣으면 글 작성에서 회원을 다시 조회할 필요가 없다.
- **작업**
  - 수정 : `Member(int id, String username)` → `Member(int id, String username, String name)`
  - 추가 : `Member.setName(name)` — `nickname` 에 넣는다
  - 수정 : `Rq.getActor()` — 토큰의 `name` 으로 `new Member(id, username, name)`
  - 수정 : `ApiV1PostController.write` 의 작성자
    - 이전 : `memberService.findById(rq.getActor().getId()).get()`
    - 이후 : `rq.getActor()` (글 컨트롤러의 `MemberService` 주입도 다시 뺌)
- **설명**
  - 강사 저장소 086-3 커밋(86강)과 같다.
  - 049-1 부터 실패하던 `t10`, `t11`(액세스 토큰으로 내 정보)이 이름을 받게 되어 다시 통과한다. 이제 모든 테스트(42개)가 통과한다.
  - 실행 확인 (user2 의 액세스 토큰, `Bearer wrong-api-key <토큰>`)
    - 글 작성 → `"authorName":"유저2"` / member 조회 0번 (050-2 에서는 1번)
    - 내 정보 → `"name":"유저2"` 이지만 날짜는 아직 `null` / 조회 0번
  - 86강 주의 : 쿼리를 줄이려고 클레임을 늘렸지만, 정보 표현(클라이언트와의 약속)과 쿼리 수 줄이기가 부딪히면 정보 표현을 따른다. 쿼리가 늘어도 각 쿼리를 최적화하면 부담이 크지 않다.

### 052-1 내 정보 최신성 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b5a44bacf0b59ed39bfb270d206e273375fbb3a9)**
- **원인** : 내 정보 API 는 토큰으로 만든 회원 객체를 그대로 돌려준다. 그래서 날짜가 `null` 이고, 토큰을 받은 뒤에 바뀐 정보(예: 이름)는 반영되지 않는다. 내 정보처럼 최신 정보를 보여 줘야 하는 API 는 JWT 에 의존하면 안 된다는 것을 테스트로 적는다(87강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t13`("내 정보, 액세스 토큰 발급 뒤 바뀐 정보도 최신으로") — user1 의 액세스 토큰을 만든 뒤 이름을 "새이름"으로 바꾸고, 그 토큰으로 내 정보를 요청하면 생성일과 바뀐 이름 "새이름"이 나와야 한다
- **설명**
  - 실패 이유 : 생성일이 `null` 이라 `JSON path "$.data.createDate" ... but: was null` 로 실패한다. (이름도 토큰에 담긴 "유저1"이다)
  - 강사 저장소 087 커밋(87강)에는 테스트가 없다. 87강이 고치는 문제를 이 테스트로 확인한다.
  - 테스트는 `@Transactional` 이라 이름 변경이 같은 영속성 컨텍스트에 남아 있고, 컨트롤러에서 같은 회원을 조회하면 바뀐 이름을 얻는다.

### 052-2 내 정보는 DB 에서 조회

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cc2b032447794b9cb8965e54bed98326825f309f)**
- **원인** : 052-1 테스트가 내 정보에 DB 의 최신 정보를 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.me` 의 회원
    - 이전 : `rq.getActor()` (토큰으로 만든 회원 객체)
    - 이후 : `memberService.findById(rq.getActor().getId()).get()` (DB 의 회원)
- **설명**
  - 강사 저장소 087 커밋(87강)과 같다. 052-1 테스트가 통과한다.
  - 누구인지 확인(인증)은 토큰으로 DB 없이 하고, 보여 줄 정보는 DB 에서 읽는다. 최신성이 중요한 곳만 조회하고, 글 작성처럼 id·이름이면 충분한 곳은 조회하지 않는다.
  - 실행 확인 (user2 의 액세스 토큰) : 내 정보 → 날짜까지 채워진 응답 / member 조회 1번. 글 작성 → member 조회 0번 그대로.

### 053-1 액세스 토큰 재발급 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4b401a2c77634b629c9daac4cf78987098482a67)**
- **원인** : 액세스 토큰은 만료가 짧다(20분). 지금은 만료되거나 틀린 토큰이 오면 apiKey 로 인증만 하고 끝나서, 클라이언트는 계속 만료된 토큰을 보낸다. 서버가 apiKey 로 새 액세스 토큰을 발급해 응답에 실어 주도록 테스트를 먼저 적는다(88강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t14`("엑세스 토큰이 만료되었거나 유효하지 않다면 apiKey를 통해서 재발급") — `Bearer user1 wrong-access-token` 으로 내 정보를 요청하면 응답 헤더 `Authorization` 에 새 토큰이 있고, `accessToken` 쿠키(`path=/`, HttpOnly)도 같은 값으로 오는지 검사
- **설명**
  - 실패 이유 : 아직 재발급하지 않아 `Response header 'Authorization' Expected: not (null or a blank string) but: was null` 로 실패한다.
  - 강사 저장소 088 커밋(88강)의 테스트(참조 이름 `t7`)와 같다.
  - 88강 비교 : 프론트엔드가 401 을 받고 재발급 요청 후 다시 시도하는 방식은 모든 요청에 재시도 로직이 필요해 번거롭다. 백엔드가 그 자리에서 재발급하면 요청은 실패하지 않고, 쿠키 방식이면 브라우저가 새 쿠키를 알아서 저장한다.

### 053-2 유효하지 않은 액세스 토큰 재발급

- **[링크](https://github.com/bin0421/NewSBB-6/commit/359120788f33870cba1fac758e012e0c2aeb3d1a)**
- **원인** : 053-1 테스트가 유효하지 않은 액세스 토큰이 오면 apiKey 로 인증한 뒤 새 토큰을 발급해 응답에 실으라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()` — 액세스 토큰이 있는데(`isAccessTokenExists`) 유효하지 않으면(`!isAccessTokenValid`) apiKey 로 찾은 회원으로 새 토큰을 만들어 `accessToken` 쿠키와 응답 헤더 `Authorization` 에 싣는다
  - 추가 : `Rq.setHeader(name, value)`
- **설명**
  - 강사 저장소 088-2 커밋(88강)과 같고, 이 단계의 `Rq` 는 참조 088-2 의 `Rq` 와 똑같다. 053-1 테스트를 포함해 모든 테스트(44개)가 통과한다.
  - 토큰이 아예 없으면(apiKey 만 보냄) 재발급하지 않는다. 토큰을 쓰는 클라이언트에게만 새 토큰을 준다.
  - 헤더 방식 클라이언트는 응답 헤더 `Authorization` 의 값으로 저장한 토큰을 바꾸고, 쿠키 방식(브라우저)은 `Set-Cookie` 로 자동으로 바뀐다.
  - 89강 실험 (커밋하지 않음, 결정 사항 16) : 참조는 만료를 10초로 줄였다가(089) 다시 20분으로 되돌린다(089-2). 이 저장소는 설정 파일을 바꾸지 않고 실행 옵션 `--custom.accessToken.expirationSeconds=10` 으로 같은 실험을 했다.
    - user2 로그인 직후 쿠키로 내 정보 → `200`, 재발급 없음
    - 12초 뒤 같은 쿠키로 내 정보 → `200` 이면서 `Set-Cookie: accessToken=<JWT>; Path=/; HttpOnly` 와 `Authorization: <JWT>` 로 새 토큰 발급
    - 새 쿠키로 다시 요청 → `200`, 재발급 없음

### 054-1 관리자 회원 다건조회 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d1cba2521bac9a01f568f9f3847a05483f04147f)**
- **원인** : 4부(스프링 시큐리티)를 시작하기 전에, 관리자만 써야 하는 API 를 하나 만든다. 먼저 관리자용 회원 다건조회(`GET /api/v1/adm/members`)를 테스트로 적는다(90강).
- **작업**
  - 추가 : `ApiV1AdmMemberControllerTest.t1`("다건조회") — 응답 배열의 길이가 전체 회원 수와 같고, 각 항목의 id·날짜·이름·username 이 회원과 같은지 검사
- **설명**
  - 실패 이유 : `ApiV1AdmMemberController` 와 `MemberService.findAll` 이 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 090-3 커밋(90강)의 테스트와 같다. 참조는 구현(090, 090-2)을 먼저 하고 테스트를 뒤에 넣는데, 강의도 "구현을 먼저 했다면 뒤늦게라도 테스트를 추가해야 한다"고 말한다. 이 저장소는 테스트를 먼저 커밋한다.
  - 관리자 API 는 응답을 `RsData` 로 감싸지 않고 목록을 바로 돌려준다(참조와 같음).

### 054-2 관리자 회원 다건조회 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9ed89679605ef27f6e5d3fadca0d79aa96c57b5e)**
- **원인** : 054-1 테스트가 관리자용 회원 다건조회 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmMemberController`(`/api/v1/adm/members`) — `getItems()` 가 전체 회원을 `MemberDto` 목록으로 응답
  - 추가 : `MemberService.findAll()`
- **설명**
  - 강사 저장소 090 커밋(90강)과 같다.
  - 실패 이유 : `MemberDto` 에는 username 이 없어 `No value at JSON path "$[0].username"` 으로 실패한다. 관리자는 회원의 아이디까지 봐야 하므로 054-3 에서 username 을 담은 DTO 로 바꾼다. (결정 사항 16)
  - 아직 아무나 이 API 를 부를 수 있다. 스프링 시큐리티가 없다면 관리자용 API 마다 "인증 → 관리자인지 확인" 코드를 직접 넣어야 한다(90강, 057 에서 다룬다).

### 054-3 회원 응답에 username 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dbc20486b1c99ed1f6bf9ae6a23c764e6c5c8d14)**
- **원인** : 관리자용 회원 목록에는 아이디(username)도 보여야 하는데, 일반 응답용 `MemberDto` 에는 없다.
- **작업**
  - 추가 : `MemberWithUsernameDto(id, createDate, modifyDate, username, name)`
  - 수정 : `ApiV1AdmMemberController.getItems` 의 응답
    - 이전 : `List<MemberDto>`
    - 이후 : `List<MemberWithUsernameDto>`
- **설명**
  - 강사 저장소 090-2 커밋(90강)과 같다. 054-1 테스트가 통과한다.
  - `MemberDto` 에 username 을 더하지 않고 따로 DTO 를 만든다. 일반 사용자가 받는 응답(글 작성자 등)에는 다른 회원의 아이디를 드러낼 필요가 없기 때문이다(최소 공개 원칙, 8강).
  - 실행 확인 : 인증 정보 없이 `GET /api/v1/adm/members` → `200`, 회원 다섯 명이 username 과 함께 나온다. 아직 아무나 볼 수 있다(057 에서 막는다).

### 055-1 내 정보 응답 형식 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1142ec6f7f90865db0d9e0e31ddcd2b6f7fb43e6)**
- **원인** : 내 정보는 "누구인지"만 알려 주면 되는 단순한 조회인데 `RsData`(`resultCode`, `msg`, `data`)로 한 번 더 감싸고 있다. 응답을 회원 정보 그대로로 줄이고 username 도 넣는다(91강). 바뀐 형식을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 내 정보 성공 테스트 6개(`t6`, `t8`, `t10`, `t11`, `t12`, `t13`)
    - 이전 : `$.resultCode`, `$.msg`, `$.data.id`, `$.data.name` …
    - 이후 : `$.id`, `$.createDate`, `$.username`, `$.name` … (`resultCode`, `msg` 검사 삭제)
- **설명**
  - 실패 이유 : 응답이 아직 `RsData` 로 감싸져 있어 6개 모두 `No value at JSON path "$.id"` 로 실패한다.
  - 강사 저장소 091 커밋(91강)의 테스트 변경과 같다. 참조는 내 정보 테스트 두 개만 바꾸지만, 이 저장소에는 내 정보 테스트가 더 있어(047, 052) 모두 바꿨다.
  - 로그인하지 않은 경우(`t7`, 401)는 오류 응답이라 `RsData` 형식 그대로다.

### 055-2 내 정보 응답 형식 간소화

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4abe2eea945e190871ac72a8eedda6e1f6185480)**
- **원인** : 055-1 테스트가 내 정보를 `RsData` 없이 회원 정보 그대로(username 포함) 응답하라고 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.me` 의 응답
    - 이전 : `RsData<MemberDto>` — "○○님의 정보입니다."
    - 이후 : `MemberWithUsernameDto`
- **설명**
  - 강사 저장소 091-2 커밋(91강)과 같다. 055-1 테스트가 통과한다.
  - 응답 본문에 `resultCode` 가 없어도 `ResponseAspect` 는 `RsData` 를 돌려주는 메서드에만 걸리므로 상태 코드는 기본값 200 이다.
  - 실행 확인 : `Bearer user2` → `200` / `{"id":4,"createDate":...,"modifyDate":...,"username":"user2","name":"유저2"}`, 인증 정보 없음 → `401-1` (오류는 그대로 `RsData`)

### 056-1 관리자 회원 단건조회 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e96bb208569f605726403a48cc894ef1a709841b)**
- **원인** : 관리자가 회원 한 명의 정보를 볼 API(`GET /api/v1/adm/members/{id}`)가 없다. 먼저 테스트로 적는다(92강).
- **작업**
  - 추가 : `ApiV1AdmMemberControllerTest.t2`("단건조회") — 1번 회원을 조회하면 id·날짜·username·이름이 그 회원과 같은지 검사
- **설명**
  - 실패 이유 : 처리할 메서드가 없어 `Handler type expected:<...ApiV1AdmMemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 092 커밋(92강)의 테스트와 같다.

### 056-2 관리자 회원 단건조회

- **[링크](https://github.com/bin0421/NewSBB-6/commit/74ca3f8d71465674627c252acd106591e34a0308)**
- **원인** : 056-1 테스트가 관리자용 회원 단건조회 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmMemberController.getItem(id)` — `GET /api/v1/adm/members/{id}`, `MemberWithUsernameDto` 로 응답
- **설명**
  - 강사 저장소 092-2 커밋(92강)과 같다. 056-1 테스트가 통과한다.
  - 없는 회원이면 `findById(id).get()` 의 `NoSuchElementException` 을 002 의 처리기가 `404-1` 로 바꾼다.
  - 실행 확인 : `/api/v1/adm/members/1` → `200` / `"username":"system","name":"시스템"`, `/99` → `404-1`. 아직 아무나 볼 수 있다(057 에서 막는다).

### 057-1 관리자 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d0d5427ea271a68e94674cda2c155fb9e3be02a2)**
- **원인** : 관리자용 회원 API(목록·단건)를 아무나 부를 수 있다. 관리자 역할을 가진 회원만 쓸 수 있어야 한다는 것을 먼저 테스트로 적는다(93강).
- **작업**
  - 수정 : 다건조회·단건조회 테스트(`t1`, `t2`) — admin 의 apiKey 를 `Authorization` 헤더에 담아 요청
  - 추가 : `t3`("다건조회, without permission"), `t4`("단건조회, without permission") — user1 의 apiKey 로 요청하면 403, `403-1`, "권한이 없습니다."
- **설명**
  - 실패 이유 : 아직 권한을 확인하지 않아 `t3`, `t4` 가 `Status expected:<403> but was:<200>` 으로 실패한다.
  - 강사 저장소 093 커밋(93강)의 테스트와 같다.

### 057-2 관리자만 관리자 회원 API 사용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/59c0a9bf04c76777357ba30a059fc37af77c038a)**
- **원인** : 057-1 테스트가 관리자 회원 API 를 관리자만 쓰게 하라고 요구한다.
- **작업**
  - 추가 : `Member.isAdmin()` — username 이 `system` 또는 `admin` 이면 관리자
  - 수정 : `ApiV1AdmMemberController.getItems`, `getItem` — `rq.getActor()` 로 인증한 뒤 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")`
- **설명**
  - 강사 저장소 093-2 커밋(93강)과 같다. 057-1 테스트가 통과한다.
  - 관리자 여부를 username 으로만 판단하므로, 액세스 토큰으로 만든 회원 객체(id·username·이름만 있음)로도 바로 판단할 수 있다.
  - 관리자 API 를 늘릴 때마다 메서드마다 "인증 → 관리자 확인" 두 줄을 반복해야 한다. 스프링 시큐리티는 이런 페이지(API 주소) 단위의 접근 권한 체크를 컨트롤러에 들어오기 전에 한곳에서 하게 해 준다(90강). 글 수정 시 작성자 확인처럼 데이터마다 다른 권한 체크는 시큐리티가 말하는 인가가 아니다.
  - 실행 확인 : `/api/v1/adm/members/1` 에 `Bearer admin` → `200`, `Bearer user1` → `403-1` "권한이 없습니다.", 인증 정보 없음 → `401-1`

### 058-1 관리자 글 개수 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/776afe509bc41565d1139ccaee51894c74ec3564)**
- **원인** : 관리자가 볼 글 통계 API(`GET /api/v1/adm/posts/count`, 전체 글 개수)가 필요하다. 먼저 테스트로 적는다(94강).
- **작업**
  - 추가 : 빈 `ApiV1AdmPostController`(`/api/v1/adm/posts`)
  - 추가 : `ApiV1AdmPostControllerTest.t1`("count") — 응답의 `all` 이 전체 글 수와 같은지 검사
- **설명**
  - 실패 이유 : 처리할 메서드가 없어 `Handler type expected:<...ApiV1AdmPostController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 094 커밋(94강)과 같다. 테스트가 컨트롤러 클래스를 쓰므로 빈 컨트롤러를 함께 넣는다.

### 058-2 관리자 글 개수 API

- **[링크](https://github.com/bin0421/NewSBB-6/commit/24ee0c6e5c1bc7e896e2d4d80478bb1b2e6f0aee)**
- **원인** : 058-1 테스트가 관리자 글 개수 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmPostController.count()` — `GET /api/v1/adm/posts/count`, 응답 `AdmPostCountResBody(all)` 에 `postService.count()`
- **설명**
  - 강사 저장소 094-2 커밋(94강)과 같다. 058-1 테스트가 통과한다.
  - 실행 확인 : 인증 정보 없이 요청해도 `200` / `{"all":3}`. 아직 아무나 볼 수 있다(058-3, 058-4 에서 막는다).

### 058-3 관리자 글 개수 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/052b5eb4b2224035acdbc702b05e0189d7ef676f)**
- **원인** : 관리자 글 개수 API 도 관리자만 써야 한다. 먼저 테스트로 적는다(94강).
- **작업**
  - 수정 : 글 개수 테스트(`t1`) — admin 의 apiKey 를 `Authorization` 헤더에 담아 요청
  - 추가 : `t2`("count, without permission") — user1 의 apiKey 로 요청하면 403, `403-1`, "권한이 없습니다."
- **설명**
  - 실패 이유 : 아직 권한을 확인하지 않아 `t2` 가 `Status expected:<403> but was:<200>` 으로 실패한다.
  - `t1` 의 변경은 강사 저장소 094-3 커밋(94강)과 같다. 참조는 권한 없는 경우를 테스트하지 않아, 이 저장소는 `t2` 를 더해 구현(058-4)과 나눴다.

### 058-4 관리자 글 개수 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/de34c061d5513b139a95236fbc1ce43165647993)**
- **원인** : 058-3 테스트가 관리자 글 개수 API 를 관리자만 쓰게 하라고 요구한다.
- **작업**
  - 수정 : `ApiV1AdmPostController.count` — `rq.getActor()` 로 인증한 뒤 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")`
- **설명**
  - 강사 저장소 094-3 커밋(94강)의 구현과 같다. 058-3 테스트가 통과한다.
  - 관리자 API 세 개(회원 목록·단건, 글 개수)에 같은 "인증 → 관리자 확인" 코드가 반복된다. 입구컷(접근 차단)을 앞에서 할수록 뒤의 코드가 간결해진다(95강). 이 반복을 스프링 시큐리티로 옮기는 것이 4부의 목표다(99강 : 이 메서드의 인증·인가 세 줄이 사라진 미래 모습).
  - 실행 확인 : `Bearer admin` → `200` / `{"all":3}`, `Bearer user1` → `403-1`
  - 95강은 코드 변경이 없어 단계로 만들지 않았다.

### 059 스프링 시큐리티 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d10af8e6e4c41f8d0a9c6dde2d538af296b6dc43)**
- **원인** : 관리자 API 마다 반복되는 인증·인가 코드를 컨트롤러 앞에서 한 번에 처리하려고 스프링 시큐리티를 도입한다(96강). 먼저 의존성만 넣고 시큐리티가 기본으로 어떻게 동작하는지 본다.
- **작업**
  - 추가 : `build.gradle.kts` 에 `spring-boot-starter-security`, `spring-boot-starter-security-test`
- **설명**
  - 강사 저장소 096 커밋(96강)과 같다.
  - 실패 이유 : 설정 없이 넣으면 시큐리티가 기본 설정으로 동작해 "로그인한 사용자"만 모든 요청을 쓸 수 있다. 컨트롤러 테스트 43개가 요청이 컨트롤러에 닿지 못해 모두 `No handler` 로 실패한다(서비스 테스트 7개는 통과). 강의가 일부러 보여 주는 실패라 (실패) 로 커밋한다. (결정 사항 16)
  - 시큐리티는 우리의 apiKey·JWT·쿠키 인증을 모르고 자기 방식대로 동작한다(96, 99강). 자체 사용자(`user`)와 실행할 때마다 바뀌는 비밀번호를 만들고, 그것으로 로그인해야만 통과시킨다.
  - 실행 확인 : `/api/v1/posts`, `/`, `/h2-console`, 로그인 API 모두 `401` + `WWW-Authenticate: Basic realm="Realm"`. 시작 로그에 `Using generated security password: <생성된 비밀번호>`

### 060 시큐리티 설정으로 모든 요청 허용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1811c5a1c03578e333be808631165d5d9208637e)**
- **원인** : 059 의 시큐리티 기본 설정은 모든 요청을 막는다. 우리 방식의 인증을 시큐리티에 연결하기 전까지는, 일단 모든 요청을 허용하고 REST API 에 맞지 않는 기본 기능을 끈다(97강).
- **작업**
  - 추가 : `SecurityConfig`(`com.back.global.security`)의 `SecurityFilterChain` 빈
    - `authorizeHttpRequests` : `/favicon.ico`, `/h2-console/**`, `/**` 모두 `permitAll()`
    - `headers.frameOptions(sameOrigin)` : H2 콘솔처럼 같은 사이트의 화면을 iframe 으로 띄울 수 있게
    - `csrf` 끔
- **설명**
  - 강사 저장소 097 커밋(97강)과 같다. 059 에서 실패하던 테스트가 모두(50개) 통과한다.
  - 설정을 빈으로 등록하면 시큐리티의 기본 설정(모두 로그인 필요, Basic 인증)이 이것으로 바뀐다.
  - CSRF 는 브라우저가 쿠키를 자동으로 보내는 점을 노려 다른 사이트에서 요청을 보내는 공격이다. 쿠키를 `SameSite=Lax`(최근 브라우저의 기본값)로 두고, 상태를 바꾸는 요청을 GET 이 아닌 POST·PUT·DELETE 로만 받고, CORS 로 허용할 출처를 엄격히 관리하면 REST API 에서는 따로 CSRF 토큰을 쓰지 않아도 된다(98강). CSRF 를 켜 두면 토큰 없는 POST 요청이 모두 거절된다.
  - 실행 확인 : `GET /api/v1/posts/1` → `200`(응답 헤더 `X-Frame-Options: SAMEORIGIN`), `Bearer user1` 로 글 작성(POST) → `201`. `/h2-console` 은 `404` 인데, 이 프로젝트 설정에서 H2 콘솔을 켜지 않았기 때문이다(시큐리티와는 무관).
  - 시작 로그에는 여전히 시큐리티가 만든 임시 비밀번호가 찍힌다. 시큐리티 자체 사용자를 쓰지 않도록 하는 일은 뒤 강의에서 한다.
  - 98~103강(CSRF·SameSite, 필터와 인터셉터, 시큐리티는 컨트롤러 실행 전에 필터로 동작, `UsernamePasswordAuthenticationFilter` 앞에 우리 필터를 둬야 함, REST API + JWT 는 시큐리티에 맞춘 추가 작업이 필요함)은 코드 변경이 없어 단계로 만들지 않았다.

### 061-1 비밀번호 암호화 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/22a334afd51584b91bda6fd2f61c4854b43387b5)**
- **원인** : 비밀번호를 평문으로 저장하고 있다. 해킹당하면 원문이 그대로 털리고, 내부 직원도 볼 수 있으며, 법으로도 암호화가 정해져 있다(104강). 비밀번호를 복호화할 수 없는 방식으로 저장하고, 로그인할 때는 같은 방식으로 비교하도록 테스트를 먼저 적는다.
- **작업**
  - 추가 : `MemberServiceTest.t4`("비밀번호는 암호화해서 저장하고, 맞는 비밀번호인지 확인할 수 있다")
    - 가입한 회원의 저장된 비밀번호가 입력한 `1234` 와 다르다
    - `memberService.checkPassword(member, "1234")` 는 예외 없이 통과하고, 틀린 비밀번호면 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")`
- **설명**
  - 실패 이유 : `MemberService.checkPassword` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 104 커밋(104강)에는 테스트가 없다.
  - 참조 104 의 `checkPassword` 는 불일치를 `401-1` 로 응답하지만, 이 저장소는 013 에서 정한 `401-2` 를 유지한다(없는 아이디가 `401-1`). (결정 사항 17)

### 061-2 비밀번호 암호화

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c5b8075bb36efaaebe9df0143fbd9dae6d1db662)**
- **원인** : 061-1 테스트가 비밀번호를 암호화해서 저장하고 `checkPassword` 로 비교하라고 요구한다.
- **작업**
  - 추가 : `SecurityConfig.passwordEncoder()` — `BCryptPasswordEncoder` 빈
  - 수정 : `MemberService.join` — 저장하기 전에 `passwordEncoder.encode(password)`
  - 추가 : `MemberService.checkPassword(member, password)` — `passwordEncoder.matches` 가 거짓이면 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")`
  - 수정 : `ApiV1MemberController.login` 의 비밀번호 비교
    - 이전 : `member.getPassword().equals(reqBody.password())`
    - 이후 : `memberService.checkPassword(member, reqBody.password())`
- **설명**
  - 강사 저장소 104 커밋(104강)과 같고, 불일치 응답 코드만 `401-1` 대신 `401-2` 로 했다. (결정 사항 17) 061-1 테스트와 기존 로그인 테스트(틀린 비밀번호 `401-2`)가 모두 통과한다.
  - BCrypt 는 되돌릴 수 없는(단방향) 해시다. 같은 비밀번호도 매번 다른 무작위 값(솔트)을 섞어 다른 결과가 나오므로 `equals` 로 비교할 수 없고, `matches` 가 저장된 값에서 솔트를 꺼내 같은 방식으로 다시 계산해 비교한다.
  - 샘플 회원도 `join` 으로 만들므로 함께 암호화된다.
  - 실행 확인 : user1 / `1234` 로그인 → `200-1`, 틀린 비밀번호 → `401-2`. DB 의 `password` 컬럼은 모두 `$2a$10$...`(BCrypt, 60자)로 저장된다.

### 062-1 커스텀 인증 필터 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3b46fee9ab4bb2b8be6a651ca9d79f4825f6719c)**
- **원인** : 시큐리티는 우리의 apiKey·JWT·쿠키 인증을 모른다. 시큐리티가 최종 인증 여부를 판단하기 전에, 우리 필터가 먼저 요청의 인증 정보를 읽어 시큐리티가 이해할 수 있는 형태로 바꿔 줘야 한다(102강). 그 필터의 뼈대를 만든다(105강).
- **작업**
  - 추가 : `CustomAuthenticationFilter`(`com.back.global.security`) — `OncePerRequestFilter` 를 상속한 `@Component`. 요청 주소를 `logger.debug` 로 남기고 다음 필터로 넘긴다(`filterChain.doFilter`)
- **설명**
  - 강사 저장소 105 커밋에 105-3 커밋을 합친 단계다. 참조는 처음에 `System.out.println` 으로 찍었다가 105-3 에서 `logger.debug` 로 바꾸는데, 이 저장소는 처음부터 `logger.debug` 를 쓴다. (결정 사항 16) 테스트를 바꾸지 않았고 모두 통과한다.
  - `OncePerRequestFilter` 는 한 요청에서 한 번만 실행되도록 보장하는 필터다. 필터는 컨트롤러보다 먼저, 요청이 서버에 들어오자마자 가로채 검사할 수 있다(100강).
  - 필터를 `@Component` 로 등록하면 스프링 부트가 자동으로 서블릿 필터로도 등록해 모든 요청에서 실행된다. 아직 시큐리티 필터 체인 안의 정해진 자리에 있지는 않다(062-2).
  - 실행 확인 : 기본 로그 레벨(INFO)에서는 필터 로그가 0줄이다. 실행 옵션 `--logging.level.com.back=DEBUG` 로 잠깐 띄워 보니 요청마다 `Processing request for /api/v1/posts/1` 같은 줄이 찍혀, 필터가 실행되고 있음을 확인했다. (062-3 에서 설정 파일로 DEBUG 를 켠다)

### 062-2 커스텀 인증 필터를 시큐리티 필터 체인에 등록

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a45b59858766278f05975041ded6efadda5dbfdf)**
- **원인** : 062-1 의 필터는 서블릿 필터로만 돌 뿐, 시큐리티 필터 체인 안에서 언제 실행되는지 정해져 있지 않다. 시큐리티가 인증 여부를 판단하기 전에(`UsernamePasswordAuthenticationFilter` 자리보다 앞) 실행돼야 한다(102, 105강).
- **작업**
  - 수정 : `SecurityConfig` — `CustomAuthenticationFilter` 를 주입받아 `addFilterBefore(customAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`
- **설명**
  - 강사 저장소 105-2 커밋(105강)과 같다. 테스트를 바꾸지 않았고 모두 통과한다.
  - 실행 확인 : `--logging.level.org.springframework.security.web=DEBUG` 로 띄우면 시큐리티 필터 체인이 이 순서로 찍힌다.
    `DisableEncodeUrlFilter` → `WebAsyncManagerIntegrationFilter` → `SecurityContextHolderFilter` → `HeaderWriterFilter` → `LogoutFilter` → **`CustomAuthenticationFilter`** → `RequestCacheAwareFilter` → `SecurityContextHolderAwareRequestFilter` → `AnonymousAuthenticationFilter` → `ExceptionTranslationFilter` → `AuthorizationFilter`
  - 폼 로그인을 켜지 않아 `UsernamePasswordAuthenticationFilter` 자체는 체인에 없지만, `addFilterBefore` 는 그 필터의 순서 값을 기준으로 자리를 잡는다. 인가를 맡는 `AuthorizationFilter` 보다 앞이라, 우리 필터가 인증 정보를 먼저 채울 수 있다.

### 062-3 com.back 로그 레벨을 DEBUG 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/401c8de634d9116e38ca8248f93c3c5da49ef194)**
- **원인** : 필터의 `logger.debug` 로그가 보이지 않는다. 스프링 부트의 기본 로그 레벨은 INFO 라 DEBUG 로그는 버려진다. 개발·테스트 중에는 우리 코드(`com.back`)의 로그를 DEBUG 까지 보는 편이 좋다(106강).
- **작업**
  - 추가 : `application.yaml` 의 `logging.level` 에 `com.back: DEBUG`
- **설명**
  - 강사 저장소 105-4 커밋(105강)과 같다. 테스트를 바꾸지 않았고 모두 통과한다.
  - 로그 레벨은 TRACE < DEBUG < INFO < WARN < ERROR 순이고, 정한 레벨 이상만 찍힌다. 운영 환경에서는 보통 INFO 이상만 남긴다.
  - 실행 확인 : 요청마다 `DEBUG c.b.g.s.CustomAuthenticationFilter : Processing request for /api/v1/posts/1` 같은 줄이 찍힌다.
  - 107강 필터 실험 (커밋하지 않음, 결정 사항 16) : 참조는 실험 두 개를 커밋했다가 원상복구한다(107, 107-2, 107-3). 이 저장소는 참조의 필터 코드로 잠깐 바꿔 실행해 보고 되돌렸다.
    - 실험 1 : `/api/` 로 시작하면 필터가 직접 404 응답을 쓰고 끝낸다 → `GET /api/v1/posts/1` 은 컨트롤러에 가지 않고 `404` / `{"resultCode": "404-1", "msg": "메롱"}`, `GET /` 은 그대로 `200`. 필터가 컨트롤러 앞에서 요청을 막을 수 있다.
    - 실험 2 : `filterChain.doFilter(...)` 를 지운다 → 모든 요청이 `200` 이지만 본문이 0바이트. 다음 필터·컨트롤러로 넘기지 않으면 아무 일도 일어나지 않는다.

### 063-1 필터에서 인증 정보 읽기 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/993a5f6f9df5c391a2ae4c0660a8c58835cfeb69)**
- **원인** : 필터가 인증하려면 먼저 요청에서 apiKey 와 액세스 토큰을 읽어야 한다. 인증이 필요 없는 요청(API 가 아닌 주소, 로그인·로그아웃·가입)은 그대로 통과시킨다(108강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — `Rq` 를 주입받아
    - `/api/` 로 시작하지 않으면 통과
    - `/api/v1/members/login`, `/api/v1/members/logout`, `/api/v1/members/join` 이면 통과
    - 그 밖에는 `Rq.getActor()` 와 같은 방식으로 `Authorization` 헤더(`Bearer apiKey accessToken`) 또는 쿠키에서 apiKey·accessToken 을 읽어 DEBUG 로그로 남기고 통과(Bearer 형식이 아니면 `ServiceException("401-2", ...)`)
  - 수정 : `Rq.getHeader`, `Rq.getCookieValue` 를 `private` → `public`
- **설명**
  - 강사 저장소 108 커밋(108강)과 같다.
  - 실패 이유 : 애플리케이션이 시작되지 않는다. 테스트 51개가 모두 `Failed to load ApplicationContext` 로 실패하고, 실행하면 `APPLICATION FAILED TO START` 와 함께 빈 순환 참조가 찍힌다. 강의(109강)가 해설하는 실패라 (실패) 로 커밋한다. (결정 사항 16)
    - `customAuthenticationFilter` → `rq` → `memberService` → `securityConfig` → `customAuthenticationFilter` …
    - 필터는 `Rq` 가, `Rq` 는 `MemberService` 가, `MemberService` 는 `PasswordEncoder` 가 필요한데, `PasswordEncoder` 빈은 `SecurityConfig` 에 있고 `SecurityConfig` 는 다시 필터가 필요하다. 스프링은 기본으로 순환 참조를 허용하지 않는다.
  - 참조의 가입 주소 `/api/v1/members/join` 은 이 프로젝트의 실제 가입 주소(`POST /api/v1/members`)와 다르다(참조와 같음). 가입 요청에는 보통 인증 정보가 없어 064 이후 필터가 그대로 통과시키므로 지금은 문제가 되지 않는다.

### 063-2 순환 참조 해결 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1a8b1e9be10a419da0dc6aeba5a51d1c266243ff)**
- **원인** : 063-1 의 빈 순환 참조(`customAuthenticationFilter` → `rq` → `memberService` → `securityConfig` → `customAuthenticationFilter`)로 애플리케이션이 시작되지 않는다. 고리의 한 곳을 끊는다(108, 109강).
- **작업**
  - 수정 : `PasswordEncoder` 빈의 위치
    - 이전 : `SecurityConfig.passwordEncoder()`
    - 이후 : `AppConfig.passwordEncoder()`
- **설명**
  - 강사 저장소 108-2 커밋(108강)과 같다. `MemberService` 가 `SecurityConfig` 대신 `AppConfig` 에서 `PasswordEncoder` 를 받으므로 고리가 끊긴다.
  - 실패 이유 : 애플리케이션은 다시 시작되지만, 필터가 이제 `Authorization` 헤더가 Bearer 형식인지 직접 검사해 `ServiceException("401-2", ...)` 를 던진다. 필터에서 난 예외는 컨트롤러 밖이라 `@RestControllerAdvice` 가 처리하지 못해, 025-1 에서 넣은 글 `t14`("with not Bearer authorization header")가 401 응답 대신 `ServiceException: 401-2 : Authorization 헤더가 Bearer 형식이 아닙니다.` 예외로 실패한다. 나머지 50개는 통과한다.
    - 참조에는 이 테스트가 없어 111강에서야 같은 문제(참조 t11 실패)가 드러나고 112강에서 고친다. 84강 때와 같이 참조 순서대로 진행하고, 066 에서 다시 통과한다. (결정 사항 16)
  - 실행 확인 : `Bearer user2 abc` 로 내 정보 → `200`, 필터 로그에 `apiKey : user2`, `accessToken : abc`. 로그인 요청은 필터가 바로 통과시켜 인증 정보 로그가 없다.

### 064 인증 정보 없는 요청은 필터 통과 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2b29269d9c570f7fc2dde3f537a244232dd08b4e)**
- **원인** : 필터는 모든 요청을 검사하지만, 로그인하지 않은 사람도 쓸 수 있는 요청(글 목록 보기 등)이 있다. 필터는 "누구인지 확인"만 하고, 인증 정보가 없다고 막지는 않는다. 막을지 말지는 시큐리티의 다른 설정이 정한다(110강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — apiKey 와 accessToken 이 둘 다 비어 있으면 바로 다음 필터로 넘긴다(`isApiKeyExists`, `isAccessTokenExists`)
- **설명**
  - 강사 저장소 110 커밋(110강)과 같다. 지금은 두 갈래 모두 `filterChain.doFilter` 로 끝나 동작은 같고, 065 에서 인증 정보가 있을 때만 인증하는 코드가 그 뒤에 붙는다.
  - 비유 : 이 필터는 모든 사람의 신분증을 확인만 하는 경비원이고, 입장 여부는 다른 경비원이 정한다(110강).
  - 실패 이유 : 063-2 와 같다. 글 `t14`(Bearer 형식 아님)가 필터 예외로 실패한다(066 에서 통과). 나머지 50개는 통과한다.

### 065 필터에서 인증 처리 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/758101496770eb11b595c4e1626044a8af7b00a5)**
- **원인** : 인증은 요청마다 딱 한 번, 컨트롤러에 들어가기 전에 하면 된다. 필터가 apiKey·accessToken 중 하나라도 있으면 직접 인증하도록 `Rq.getActor()` 의 인증 코드를 필터로 가져온다(111강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — 인증 정보가 있으면 `Rq.getActor()` 와 같은 순서로 인증한다
    - 액세스 토큰이 유효하면 `payload` 로 회원 객체를 만들고, 아니면 apiKey 로 회원을 찾는다(없으면 `ServiceException("401-3", ...)`)
    - 액세스 토큰이 있는데 유효하지 않으면 새로 발급해 `accessToken` 쿠키와 `Authorization` 응답 헤더에 싣는다
  - 추가 : 필터에 `MemberService` 주입
  - 수정 : `Rq.setHeader` 를 `private` → `public`
- **설명**
  - 강사 저장소 111 커밋(111강)과 같다. 지금은 `Rq.getActor()` 와 인증 코드가 중복된다. 인증을 필터에서 한 번만 하게 되면 `Rq` 쪽 코드는 나중에 없앤다(111강).
  - 실패 이유 : 필터가 던진 `ServiceException` 이 처리되지 않는다. 강의가 말한 대로 없는 apiKey 테스트 `t11` 이 `ServiceException: 401-3 : API 키가 유효하지 않습니다.` 로 실패하고, 063-2 부터 실패 중인 `t14`(Bearer 형식 아님)도 그대로 실패한다. 나머지 49개는 통과한다. 강의가 보여 주는 실패라 (실패) 로 커밋한다. (결정 사항 16)

### 066 필터 인증 실패 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/194062ef71938a48c1ace253f6a56e4339891493)**
- **원인** : 필터에서 던진 `ServiceException` 은 컨트롤러 밖이라 `@RestControllerAdvice` 가 처리하지 못한다. 필터에서는 예외를 직접 잡아 응답을 써야 한다(112강).
- **작업**
  - 수정 : `CustomAuthenticationFilter.doFilterInternal` — 기존 로직을 `work(...)` 로 옮기고, `ServiceException` 을 잡아 `RsData` 의 상태 코드와 `resultCode`·`msg` 를 JSON 으로 직접 쓴다
  - 수정 : 없는 apiKey 테스트(`t11`), Bearer 형식 아님 테스트(`t14`) — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 강사 저장소 112 커밋(112강)과 같다. 063-2 부터 실패하던 `t14` 와 065 부터 실패하던 `t11` 이 다시 통과하고, 모든 테스트(51개)가 통과한다.
  - 이제 apiKey 가 틀리면 컨트롤러에 들어가기 전에 필터에서 막힌다(입구컷). 컨트롤러가 실행되지 않으므로 테스트에서 처리한 컨트롤러·메서드를 검사할 수 없어 그 두 줄을 뺀다. 참조는 `t11` 만 바꾸지만, 이 저장소에는 `t14` 도 있어 함께 바꿨다.
  - 인증 정보가 아예 없으면 필터는 통과시키고 컨트롤러의 `rq.getActor()` 가 `401-1` 로 응답한다(064).
  - 알려진 문제 (참조와 같음, 결정 사항 16) : 응답의 Content-Type 을 `application/json`(charset 없음)으로 정해서, 실제 서버에서는 한글 메시지가 깨진다. MockMvc 테스트는 JSON 을 UTF-8 로 읽어 통과한다.
  - 실행 확인 (글 작성)
    - `Bearer wrong-api-key` → `401` / `"resultCode": "401-3"`, `"msg": "API ?? ???? ????."` (한글 깨짐, 응답 헤더 `Content-Type: application/json;charset=ISO-8859-1`)
    - `Authorization: user2`(Bearer 없음) → `401` / `"resultCode": "401-2"` (메시지 깨짐)
    - 인증 정보 없음 → `401` / `401-1` "로그인 후 이용해주세요." (컨트롤러에서 응답해 정상)
    - `Bearer user2` → `201`

### 067 인증 결과를 시큐리티 컨텍스트에 등록

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ac3193631b0ad5d56b0671300ff5107c4e1ba340)**
- **원인** : 필터가 우리 방식(apiKey·액세스 토큰)으로 인증에 성공해도 시큐리티는 그 사실을 모른다. 시큐리티는 `Member` 를 모르기 때문이다. 인증에 성공했으면 시큐리티가 이해하는 형태로 바꿔 직접 알려 줘야 한다(113, 114강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — 인증한 회원으로 시큐리티의 `User`(username, 빈 비밀번호, 권한 없음)를 만들고, 그것으로 `UsernamePasswordAuthenticationToken` 을 만들어 `SecurityContextHolder.getContext().setAuthentication(...)` 에 넣는다
- **설명**
  - 강사 저장소 114 커밋(114강)과 같다. 아직 모든 요청을 허용하는 설정이라 응답은 바뀌지 않고, 테스트도 바꾸지 않았으며 모두 통과한다.
  - `SecurityContext` 는 "지금 이 요청을 보낸 사람이 누구인지"를 요청이 끝날 때까지 기억하는 임시 메모장이다. 요청마다 따로 만들어지고 끝나면 비워져 다른 요청과 섞이지 않는다(114강). 이후의 시큐리티 필터(인가)는 여기에 기록된 정보를 보고 판단한다.
  - 시큐리티가 원래 하던 "username·password 로 인증"은 하지 않는다. 인증은 우리 필터가 하고, 시큐리티에는 결과만 넘긴다(116강).
  - 실행 확인 (`--logging.level.org.springframework.security=DEBUG`)
    - 인증 정보가 없는 요청 : `Set SecurityContextHolder to anonymous SecurityContext` (익명 사용자로 처리)
    - `Bearer user1`, `Bearer admin` 으로 보낸 요청 : 이 줄이 찍히지 않는다. 이미 우리 필터가 인증된 사용자로 등록했기 때문이다.
    - 응답은 이전과 같다 (내 정보 `200`, 관리자 API 에 `Bearer user1` → 컨트롤러가 `403-1`, 인증 정보 없음 → `401-1`)

### 068 시큐리티 사용자에 id·이름 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bcb2b78a307f17ffc266a3f1cfbd7af883f12deb)**
- **원인** : 시큐리티가 기본으로 쓰는 `User` 클래스에는 username·비밀번호·권한만 있고 회원 id·이름을 담을 곳이 없다(115강).
- **작업**
  - 추가 : `SecurityUser`(`com.back.global.security`) — 시큐리티의 `User` 를 상속하고 `id`, `name` 필드를 더한 클래스
  - 수정 : `CustomAuthenticationFilter` 가 시큐리티에 넘기는 사용자
    - 이전 : `new User(username, "", List.of())`
    - 이후 : `new SecurityUser(id, username, name, List.of())`
- **설명**
  - 강사 저장소 115 커밋(115강)과 같다. 응답은 바뀌지 않고 테스트도 모두 통과한다.
  - 비밀번호 자리는 빈 문자열이다. 이 객체는 시큐리티가 인증하려고 쓰는 것이 아니라, 우리가 이미 인증한 회원을 시큐리티가 이해하는 형태로 바꾼 것일 뿐이다. JWT 방식에서 시큐리티는 인가만 맡는다(116강).
  - 실행 확인 : 067 과 같다. `Bearer user1` 요청은 익명으로 처리되지 않고, 응답도 그대로다.

### 069 관리자에게 ROLE_ADMIN 권한 부여

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6455658a0cb84c4ac613e0aa0bc6a8d5e47ddef9)**
- **원인** : 시큐리티가 "관리자만 이 주소에 들어올 수 있다"는 인가를 하려면, 요청자가 관리자인지를 권한(authority) 형태로 알아야 한다(118강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — `member.isAdmin()` 이면 `SimpleGrantedAuthority("ROLE_ADMIN")` 권한을, 아니면 빈 권한 목록을 `SecurityUser` 에 넣는다
- **설명**
  - 강사 저장소 118 커밋(118강)과 같다. 아직 이 권한을 쓰는 설정이 없어 응답은 바뀌지 않고 테스트도 모두 통과한다.
  - 시큐리티에서 역할(role)은 `ROLE_` 로 시작하는 권한 이름이다. 설정에서 `hasRole("ADMIN")` 이라고 쓰면 `ROLE_ADMIN` 권한이 있는지 확인한다(070-1).

### 070-1 관리자 API 인가를 시큐리티 설정으로 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4e0df89947608c80f455bec1e0bd2a065a0bfad8)**
- **원인** : 관리자 API 마다 컨트롤러에서 "인증 → 관리자 확인"을 직접 하고 있다. 이 인가를 시큐리티 설정 한곳에서 선언적으로 처리한다(119강).
- **작업**
  - 수정 : `SecurityConfig` 의 `authorizeHttpRequests` 에 `.requestMatchers("/api/*/adm/**").hasRole("ADMIN")` 추가 (`/**` 의 `permitAll()` 보다 위)
- **설명**
  - 강사 저장소 119 커밋(119강)과 같다.
  - `authorizeHttpRequests` 는 위에 적은 규칙부터 먼저 맞춰 본다. `/**` 의 `permitAll()` 보다 아래에 두면 관리자 규칙은 적용되지 않는다(119강).
  - `/api/*/adm/**` 에서 `*` 는 경로 한 칸(`v1`, `v2` 등), `**` 는 그 뒤의 여러 칸 전체다.
  - 실패 이유 : 관리자가 아니면 이제 컨트롤러에 들어가기 전에 시큐리티가 막는다. 그래서 컨트롤러가 처리했는지 검사하는 권한 테스트 3개(관리자 회원 `t3`, `t4`, 관리자 글 개수 `t2`)가 `No handler` 로 실패한다. 강의가 보여 주는 중간 단계라 (실패) 로 커밋한다. (결정 사항 18)
  - 실행 확인 : 관리자 회원 단건조회에 `Bearer admin` → `200`. `Bearer user1` 과 인증 정보 없음은 둘 다 시큐리티가 막아 `403`. 다만 본문이 우리 형식이 아닌 스프링 기본 오류 응답(`{"timestamp":...,"status":403,"error":"Forbidden","path":...}`)이다(070-3 에서 바꾼다).

### 070-2 관리자 권한 테스트의 컨트롤러 검사 삭제 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ca94ccdd5a1d4d32c164f0a75bb0a1b7b2ae46b1)**
- **원인** : 이제 관리자가 아닌 요청은 컨트롤러에 들어가지 못하고 입구에서 막힌다. 컨트롤러가 처리했는지 검사하는 줄은 더 이상 맞지 않는다(119강).
- **작업**
  - 수정 : 관리자 회원 권한 테스트(`t3`, `t4`), 관리자 글 개수 권한 테스트(`t2`) — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 관리자 회원 테스트의 변경은 강사 저장소 119-2 커밋(119강)과 같다. 관리자 글 개수 `t2` 는 이 저장소에만 있는 테스트라 함께 바꿨다. (결정 사항 18)
  - 실패 이유 : 시큐리티가 막을 때 응답 본문이 스프링 기본 오류 형식이라 세 테스트가 `No value at JSON path "$.resultCode"` 로 실패한다(070-3 에서 통과). 강의가 보여 주는 중간 단계라 (실패) 로 커밋한다.

### 070-3 시큐리티 인증·인가 실패 응답 형식

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2d0086822a144c1ad2bc4aaa7c74852295ca852b)**
- **원인** : 시큐리티가 막을 때 스프링 기본 오류 형식(`timestamp`, `status`, `error`, `path`)으로 응답해, 우리 API 의 오류 형식(`resultCode`, `msg`)과 다르다. 인증·인가에 실패했을 때의 응답을 우리 방식에 맞춘다(119강).
- **작업**
  - 수정 : `SecurityConfig` 에 `exceptionHandling` 추가
    - `authenticationEntryPoint` : 인증되지 않은 사용자가 막히면 401 / `{"resultCode": "401-1", "msg": "로그인 후 이용해주세요."}`
    - `accessDeniedHandler` : 인증은 됐지만 권한이 없으면 403 / `{"resultCode": "403-1", "msg": "권한이 없습니다."}`
    - 둘 다 Content-Type `application/json;charset=UTF-8`
- **설명**
  - 강사 저장소 119-3 커밋(119강)과 같다. 070-2 에서 실패하던 테스트 3개가 통과하고, 모든 테스트(51개)가 통과한다.
  - 시큐리티는 "누구인지 모름"(익명)과 "누구인지는 알지만 권한 없음"을 구분해 앞의 경우는 entry point, 뒤의 경우는 access denied handler 를 부른다. 그래서 관리자 API 에 인증 정보 없이 오면 403 이 아니라 401 이 된다.
  - 여기서는 charset 을 UTF-8 로 정해 실제 서버에서도 한글이 깨지지 않는다. (066 의 필터 오류 응답은 charset 이 없어 깨진다)
  - 실행 확인 : 관리자 회원 단건조회에 `Bearer user1` → `403` / `"resultCode": "403-1"`, `"msg": "권한이 없습니다."`, 인증 정보 없음 → `401` / `"resultCode": "401-1"`, `"msg": "로그인 후 이용해주세요."`, `Bearer admin` → `200`

### 070-4 관리자 API 의 수동 권한 체크 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bf4193c1cc628012109ec23328fde3d1ce4a6fc9)**
- **원인** : 이제 시큐리티가 관리자 API 의 인가를 맡으므로, 컨트롤러 메서드마다 넣었던 "인증 → 관리자 확인" 코드는 필요 없다(119강).
- **작업**
  - 삭제 : `ApiV1AdmMemberController.getItems`, `getItem`, `ApiV1AdmPostController.count` 의 `rq.getActor()` + `isAdmin()` 확인 코드, 두 컨트롤러의 `Rq` 주입
- **설명**
  - 강사 저장소 119-4 커밋(119강)과 같다. 테스트를 바꾸지 않았고 모두 통과한다.
  - 99강에서 본 "미래의 모습"이 됐다. 관리자 컨트롤러에는 업무 코드만 남고, 접근 권한은 `SecurityConfig` 의 `/api/*/adm/**` 규칙 한 줄이 맡는다. 관리자 API 를 새로 만들어도 이 주소 아래에 두기만 하면 된다.
  - 실행 확인 : 관리자 글 개수에 `Bearer admin` → `200` / `{"all":3}`, `Bearer user1` → `403-1`, 관리자 회원 목록에 인증 정보 없음 → `401-1`

### 071-1 로그인 필요한 API 를 시큐리티 설정으로 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1e004a222465dd1ac7daa38767612533fff1ae92)**
- **원인** : 로그인이 필요한 API 도 지금은 일단 컨트롤러에 들어간 뒤 `rq.getActor()` 가 `401-1` 로 막는다. 로그인 여부도 시큐리티 설정에서 선언적으로 처리해, 로그인하지 않은 요청은 입구에서 막는다(120강).
- **작업**
  - 수정 : `SecurityConfig` 의 `authorizeHttpRequests`
    - 누구나 : GET `/api/*/posts`, `/api/*/posts/{id:\d+}`, `/api/*/posts/{postId:\d+}/comments`, `/api/*/posts/{postId:\d+}/comments/{id:\d+}` / `/api/*/members/login`, `/api/*/members/logout` / POST `/api/*/members`(가입)
    - 관리자만 : `/api/*/adm/**`
    - 로그인한 사용자만 : 그 밖의 `/api/*/**`
    - API 가 아닌 주소 : 누구나(`anyRequest().permitAll()`)
    - 삭제 : `/favicon.ico`, `/h2-console/**`, `/**` 의 개별 `permitAll()` (마지막 `anyRequest().permitAll()` 에 포함)
- **설명**
  - 강사 저장소 120 커밋(120강)과 같다.
  - `{id:\d+}` 는 숫자일 때만 맞는 경로 변수다. 예를 들어 `/api/v1/posts/write` 같은 숫자가 아닌 주소는 이 규칙에 걸리지 않는다.
  - 실패 이유 : 로그인 없이 보내는 요청이 컨트롤러에 들어가지 못해, 컨트롤러가 처리했는지 검사하는 테스트 2개(글 작성 `t10` "without Authorization header", 내 정보 `t7` "로그인하지 않음")가 `No handler` 로 실패한다. 강의가 보여 주는 중간 단계라 (실패) 로 커밋한다. (결정 사항 18)
  - 실행 확인 (인증 정보 없음) : 글 작성·내 정보 → 시큐리티가 `401` / `"resultCode": "401-1"`. 댓글 단건조회 `200`, 가입 `201`, 로그아웃 `200`, 홈(`/`) `200` 은 그대로 된다.

### 071-2 로그인 없는 요청 테스트의 컨트롤러 검사 삭제

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6786086008570e79cbe57b3bf15c2b81d794cf03)**
- **원인** : 로그인하지 않은 요청은 이제 컨트롤러에 들어가지 못하고 시큐리티가 막는다. 컨트롤러가 처리했는지 검사하는 줄은 더 이상 맞지 않는다(120강).
- **작업**
  - 수정 : 글 작성 `t10`("without Authorization header"), 내 정보 `t7`("로그인하지 않음") — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 글 작성 테스트의 변경은 강사 저장소 120-2 커밋(120강)과 같다. 내 정보 `t7` 은 이 저장소에만 있는 테스트라 함께 바꿨다. (결정 사항 18) 071-1 에서 실패하던 두 테스트가 통과하고, 모든 테스트(51개)가 통과한다.
  - 응답 코드와 메시지(401 / `401-1` "로그인 후 이용해주세요.")는 그대로다. 컨트롤러의 `rq.getActor()` 대신 070-3 의 시큐리티 entry point 가 같은 응답을 만든다.
  - 121강 실험 (커밋하지 않음, 결정 사항 18) : 참조는 글 상세보기(`GET /api/*/posts/{id}`)를 누구나 볼 수 있는 목록에서 뺐다가(121) 바로 되돌린다(121-2). 이 저장소는 참조의 설정으로 잠깐 바꿔 실행해 보고 되돌렸다.
    - 인증 정보 없이 `GET /api/v1/posts/1` → `401` / `401-1` "로그인 후 이용해주세요."
    - `Bearer user1` → `200`, 글 목록 `GET /api/v1/posts` 는 그대로 `200`
    - 설정 한 줄로 컨트롤러 코드를 건드리지 않고 어떤 API 를 로그인 필요로 할지 바꿀 수 있다.

### 072-1 갱신된 참조 반영 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e2d680cd59e521d5dfb95e25a2082c60f573ed10)**
- **원인** : 이 저장소가 063\~066 을 만든 뒤 강사 저장소의 108\~112 커밋이 다시 쓰였다. 갱신된 참조의 필터는 (1) 값 없이 `Authorization: Bearer` 만 오면 "Bearer 형식이 아님"이 아니라 "인증 정보 없음"으로 보고, (2) 필터가 직접 쓰는 실패 응답의 Content-Type 에 `charset=UTF-8` 을 붙여 한글이 깨지지 않게 한다. 이 두 동작을 먼저 테스트로 적는다. (결정 사항 18)
- **작업**
  - 추가 : 글 작성 테스트 `t17`("with empty Bearer authorization header") — `Authorization: Bearer` 로 글을 쓰면 401, `401-1`, "로그인 후 이용해주세요."
  - 수정 : 없는 apiKey 테스트(`t11`), Bearer 형식 아님 테스트(`t14`) — 응답 Content-Type 이 `application/json;charset=UTF-8` 인지 검사
- **설명**
  - 실패 이유 : `t17` 은 필터가 `"Bearer"` 를 Bearer 형식이 아니라고 보고 `JSON path "$.resultCode" expected:<401-1> but was:<401-2>` 로, `t11`·`t14` 는 `Content type expected:<application/json;charset=UTF-8> but was:<application/json>` 로 실패한다.
  - 값 없는 `Bearer` 헤더는 Swagger 의 Authorize 칸이나 Postman 의 토큰 변수가 비어 있을 때 흔히 온다. 이것은 형식이 틀린 것이 아니라 아직 로그인하지 않은 것이다.
  - MockMvc 는 JSON 본문을 UTF-8 로 읽어서, charset 이 없어도 한글 메시지 검사는 통과한다. 그래서 Content-Type 자체를 검사한다.

### 072-2 갱신된 참조의 필터 변경 반영

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2eedbc54ed2a18fd37eec5296c33d6f41f614744)**
- **원인** : 072-1 테스트가 갱신된 참조의 필터 동작(값 없는 `Bearer` 헤더 = 인증 정보 없음, 실패 응답 UTF-8)을 요구한다.
- **작업**
  - 수정 : `CustomAuthenticationFilter`
    - 헤더가 정확히 `"Bearer"` 이면 뒤에 공백을 붙여 `"Bearer "` 로 본다. 그러면 apiKey·accessToken 이 모두 비어 인증 정보 없는 요청으로 처리된다
    - 실패 응답의 Content-Type
      - 이전 : `application/json`
      - 이후 : `application/json;charset=UTF-8`
- **설명**
  - 갱신된 강사 저장소의 108 커밋(`362dc9b`)과 112 커밋(`966113f`)이 예전 커밋(`d7c8b83`, `227690f`)과 다른 부분만 반영했다. 이 단계 뒤 필터는 갱신된 참조의 112 커밋 시점과 같다. 072-1 테스트가 통과하고, 모든 테스트(52개)가 통과한다.
  - 값 없는 `Bearer` 로 보호된 API 를 부르면 필터는 그냥 통과시키고, 시큐리티의 entry point(070-3)가 `401-1` 로 응답한다.
  - 066 에 적은 "필터 실패 응답의 한글이 실제 서버에서 깨지는 문제"가 이 단계에서 해결된다.
  - 실행 확인 (글 작성)
    - `Bearer wrong-api-key` → `401` / `"resultCode": "401-3"`, `"msg": "API 키가 유효하지 않습니다."` (실제 서버에서도 한글 정상)
    - `Authorization: Bearer` → `401` / `"resultCode": "401-1"`, `"msg": "로그인 후 이용해주세요."`

### 073 Rq 의 자체 인증 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e119b15f33c52fde04fa16ae345f20990fb21fb6)**
- **원인** : 065 부터 필터가 요청마다 인증을 하는데, 컨트롤러가 부르는 `Rq.getActor()` 도 같은 인증을 한 번 더 한다. 인증은 요청마다 필터에서 한 번만 하면 된다(111, 122강).
- **작업**
  - 수정 : `Rq`
    - 이전 : `getActor()` 가 헤더·쿠키에서 apiKey·토큰을 읽어 직접 인증(약 50줄), `MemberService` 주입
    - 이후 : 필드 `actor` 와 `@Getter`·`@Setter` 만 둔다. `@RequestScope` 를 다시 붙인다
  - 수정 : `CustomAuthenticationFilter` — 인증한 회원을 `rq.setActor(member)` 로 넣는다
- **설명**
  - 강사 저장소 122 커밋(122강)과 같다. 이 단계 뒤 `Rq`·필터·`SecurityConfig` 는 참조 122 시점과 같다. 테스트를 바꾸지 않았고 모두(52개) 통과한다.
  - `Rq` 가 요청마다 다른 값(`actor`)을 필드에 들고 있게 됐으므로, 022 에서 뺐던 `@RequestScope` 가 다시 꼭 필요하다(35강 : 요청별 값을 필드에 저장하면 요청 스코프가 필요하다). 싱글톤인 필터와 컨트롤러에는 `Rq` 프록시가 주입되고, 프록시는 지금 요청의 `Rq` 로 연결된다.
  - 로그인이 필요한 API 는 071 부터 시큐리티가 미리 막으므로, 컨트롤러에서 `rq.getActor()` 가 `null` 일 일은 없다.
  - 실행 확인
    - `Bearer user1` 로 내 정보 → `200`, `Bearer user2` 로 글 작성 → `201`, user1 의 글 삭제 → `403-2`, 인증 정보 없이 글 작성 → 시큐리티가 `401-1`
    - `Bearer user2 wrong-access-token` → `200` 과 함께 `Set-Cookie: accessToken=<JWT>`, `Authorization: <JWT>` 가 한 번씩 온다. 재발급 코드는 이제 필터에만 있다. (072-2 까지는 필터와 `Rq.getActor()` 둘 다 재발급 코드를 갖고 있었다)

### 074 Rq 의 사용자를 시큐리티 컨텍스트에서 복원

- **[링크](https://github.com/bin0421/NewSBB-6/commit/095e170f56faa8e3b7c4aa017b18b6474428216b)**
- **원인** : 067 부터 필터는 인증한 사용자를 시큐리티 컨텍스트에 `SecurityUser` 로 넣는다. 073 에서는 같은 사용자를 `Rq` 의 필드에도 한 번 더 넣었다. 시큐리티 컨텍스트에 이미 있으니 `Rq` 는 거기서 꺼내 쓰면 된다(123강).
- **작업**
  - 수정 : `Rq`
    - 이전 : `@RequestScope`, 필드 `actor` 와 `@Getter`·`@Setter`
    - 이후 : `getActor()` 가 `SecurityContextHolder` 의 인증 정보에서 `SecurityUser` 를 꺼내 `new Member(id, username, name)` 으로 복원한다. 인증 정보가 없으면 `null`. `@RequestScope` 제거
  - 수정 : `CustomAuthenticationFilter` — `rq.setActor(member)` 삭제
- **설명**
  - 강사 저장소 123 커밋(123강)과 같다. 테스트를 바꾸지 않았고 모두(52개) 통과한다.
  - `Rq` 가 다시 요청별 값을 필드에 갖지 않으므로 `@RequestScope` 가 필요 없다(022, 35강과 같은 이유). 시큐리티 컨텍스트는 요청마다 따로 있다(124강). 그래서 싱글톤 `Rq` 가 꺼내도 지금 요청의 사용자가 나온다.
  - 복원한 `Member` 는 068 에서 `SecurityUser` 에 넣은 id·username·이름만 가진 객체다. DB 를 조회하지 않는다. 글 작성자 확인이나 내 정보처럼 더 필요한 곳은 지금처럼 id 로 다시 조회한다.
  - 실행 확인 : 073 과 같다. `Bearer user1` 로 내 정보 `200`, `Bearer user2` 로 글 작성 `201`, user1 의 글 삭제 `403-2`, 인증 정보 없이 글 작성 `401-1`, 잘못된 액세스 토큰이면 재발급 쿠키·헤더가 온다.

### 075 내 정보 Bearer 형식 아님 테스트 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/40661eae23c2c18dd590e1510f667a1c3c62385f)**
- **원인** : 125강은 필터가 직접 쓰는 오류 응답을 잭슨으로 만들도록 바꾼다. 바꾸기 전에 필터의 오류 응답이 지금처럼 나오는지 지켜 줄 테스트를 먼저 둔다(125강).
- **작업**
  - 추가 : 회원 테스트 `t15`("Authorization 헤더가 Bearer 형식이 아닐 때 오류") — `Authorization: key` 로 내 정보를 요청하면 401, `401-2`, "Authorization 헤더가 Bearer 형식이 아닙니다."
- **설명**
  - 강사 저장소 125 커밋(125강)의 테스트와 같다. 번호만 이 저장소에 맞게 `t15` 로 했다.
  - 이미 되는 동작이라 처음부터 통과한다. 81강(048)처럼 한 커밋으로 한다. (결정 사항 19)
  - 글 작성 `t14` 가 같은 오류를 글 작성에서 확인한다. 이 테스트는 GET 요청, 그리고 로그인해야 하는 회원 API 에서도 필터가 먼저 같은 오류를 내는지 확인한다.

### 076-1 필터 실패 응답을 잭슨으로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/28e9c83dd7f9a8d47b145b9ddb55ada08e484ad5)**
- **원인** : 필터가 오류 응답 JSON 을 문자열 틀(`"""..."""`)에 값을 끼워 직접 만든다. 메시지에 `"` 같은 문자가 들어가면 JSON 이 깨질 수 있다. 객체를 JSON 으로 바꾸는 일은 잭슨(`ObjectMapper`)에 맡긴다(125강).
- **작업**
  - 수정 : `CustomAuthenticationFilter`
    - `ObjectMapper` 주입
    - 실패 응답 본문
      - 이전 : 문자열 틀에 `resultCode`, `msg` 를 끼워 넣음
      - 이후 : `objectMapper.writeValueAsString(rsData)`
- **설명**
  - 강사 저장소 125-2 커밋(125강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - `ObjectMapper` 는 스프링부트 4(잭슨 3)의 `tools.jackson.databind.ObjectMapper` 다. 스프링이 만들어 둔 빈을 주입받는다.
  - 응답 본문은 컨트롤러가 돌려주는 `RsData` 와 같은 모양이 된다. 이전과 달리 `"data":null` 이 함께 오고, 줄바꿈 없이 한 줄이다. `statusCode` 는 `@JsonIgnore` 라 나오지 않는다.
  - 실행 확인 : `Authorization: key` 로 내 정보 → `401` / `Content-Type: application/json;charset=UTF-8` / `{"resultCode":"401-2","msg":"Authorization 헤더가 Bearer 형식이 아닙니다.","data":null}`. 없는 apiKey → `401-3` 도 같은 모양이다.
  - 시큐리티가 만드는 401·403 응답(`SecurityConfig`)은 아직 문자열 틀이다. 다음 단계에서 바꾼다.

### 076-2 시큐리티 401·403 응답을 잭슨으로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/acef288c93082075a5575cc4b1304fb9733bf147)**
- **원인** : 시큐리티 설정의 401·403 응답(070-3)도 문자열 틀로 JSON 을 만든다. 필터처럼 `RsData` 객체를 잭슨으로 바꾼다(125강).
- **작업**
  - 수정 : `SecurityConfig`
    - `ObjectMapper` 주입
    - `authenticationEntryPoint` 의 본문 : `objectMapper.writeValueAsString(new RsData<Void>("401-1", "로그인 후 이용해주세요."))`
    - `accessDeniedHandler` 의 본문 : `objectMapper.writeValueAsString(new RsData<Void>("403-1", "권한이 없습니다."))`
- **설명**
  - 강사 저장소 125-3 커밋(125강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 이제 컨트롤러, 필터, 시큐리티가 만드는 실패 응답이 모두 같은 `RsData` 모양(`resultCode`, `msg`, `data`)이다.
  - 실행 확인 : 인증 정보 없이 내 정보 → `401` / `{"resultCode":"401-1","msg":"로그인 후 이용해주세요.","data":null}`, `Bearer user1` 로 관리자 회원 목록 → `403` / `{"resultCode":"403-1","msg":"권한이 없습니다.","data":null}`. 둘 다 `application/json;charset=UTF-8` 이고 한글이 정상이다.
  - 인증 정보 없이 보호된 API 를 부르면 응답에 `Set-Cookie: JSESSIONID=...` 가 붙는다. 시큐리티가 로그인 뒤 돌아갈 요청을 세션에 저장하기 때문이다. 080(129강)에서 다시 본다.

### 077 Ut.json 도입

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7a324f11a4d5e395d7d8c92573d734119dd812ed)**
- **원인** : JSON 이 필요한 클래스마다 `ObjectMapper` 를 주입받고 `writeValueAsString` 의 예외를 신경 써야 한다. 어디서든 한 줄로 JSON 을 만들 수 있게 유틸 함수로 모은다(126강).
- **작업**
  - 추가 : `Ut.json.toString(object)`, `Ut.json.toString(object, defaultValue)` — 객체를 JSON 문자열로 바꾼다. 실패하면 `defaultValue`(기본 `null`)
    - 이 단계에서는 `Ut.json` 안에서 `new ObjectMapper()` 로 만든 객체를 쓴다
  - 수정 : `CustomAuthenticationFilter`, `SecurityConfig` — `ObjectMapper` 주입을 빼고 `Ut.json.toString(...)` 사용
- **설명**
  - 강사 저장소 126 커밋(126강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - `Ut.jwt`(049) 처럼 정적 중첩 클래스로 묶어서, 쓰는 쪽에서 `Ut.json.toString(rsData)` 로 읽힌다.
  - 실행 확인 : 076-2 와 같은 응답이 나온다(`401-2`, `401-3`, `401-1`, `403-1`, 모두 `"data":null` 포함 한 줄 JSON, 한글 정상).
  - `new ObjectMapper()` 는 스프링부트가 설정 파일(`application.yaml`)의 잭슨 설정을 적용해 만든 객체와 다른 객체다. 다음 단계에서 스프링의 것으로 바꾼다.

### 078-1 Ut.json 이 스프링의 ObjectMapper 사용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/718bbf3abc72dc2386f99b8f70f278651bcbd082)**
- **원인** : 077 의 `Ut.json` 은 `new ObjectMapper()` 로 따로 만든 객체를 쓴다. 이 객체에는 스프링부트가 `application.yaml` 의 잭슨 설정을 적용해 만든 `ObjectMapper` 의 설정이 없다. 앱 전체가 같은 JSON 규칙을 쓰도록 스프링의 것 하나로 통일한다(127강).
- **작업**
  - 수정 : `AppConfig` — 정적 필드 `objectMapper`(`@Getter`)와, 스프링 빈을 받아 그 필드에 넣는 `@Autowired` setter 추가
  - 수정 : `Ut.json.toString` — `new ObjectMapper()` 를 지우고 `AppConfig.getObjectMapper()` 사용
- **설명**
  - 강사 저장소 127 커밋(127강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 정적 필드에 빈을 넣는 방법은 `AppConfig.environment`(54강)와 같다.
  - 강의가 짚는 대로 객체 하나를 아끼려는 것이 아니다. 설정 파일의 잭슨 설정이 적용된 하나의 `ObjectMapper` 로 통일하려는 것이다.
  - 하지만 `standard` 패키지의 `Ut` 가 `global` 의 스프링 설정 클래스(`AppConfig`)를 알게 된 좋지 않은 구조다. 다음 단계에서 고친다.
  - 실행 확인 : 077 과 같은 응답이 나온다(`401-2`, `401-3`, `401-1`, `403-1`).

### 078-2 Ut 가 AppConfig 를 모르게

- **[링크](https://github.com/bin0421/NewSBB-6/commit/90980198e1e2ea860855e935f1ad6f1f3491e056)**
- **원인** : 078-1 에서 `standard` 패키지의 `Ut` 가 `global.app.AppConfig` 를 import 한다. `standard` 의 클래스는 스프링도, 이 프로젝트의 다른 패키지도 몰라야 다른 프로젝트에 그대로 가져가 쓸 수 있다. 방향을 뒤집어, 스프링 쪽(`AppConfig`)이 `Ut` 에 `ObjectMapper` 를 넣어 준다(127강).
- **작업**
  - 수정 : `Ut.json` — `public static ObjectMapper objectMapper` 필드를 두고 그것을 쓴다. `AppConfig` import 삭제
  - 수정 : `AppConfig` — `@PostConstruct` 메서드에서 `Ut.json.objectMapper = objectMapper` 로 넣는다
- **설명**
  - 강사 저장소 127-2 커밋(127강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 이제 `src/main/java/com/back/standard` 안에는 `com.back` 의 다른 패키지를 import 하는 줄이 없다. 의존 방향은 `global → standard` 하나뿐이다.
  - `@PostConstruct` 는 빈의 의존성 주입(`@Autowired` setter 포함)이 끝난 뒤 한 번 실행된다. 그래서 이때 `objectMapper` 에는 스프링의 객체가 들어 있다.
  - 실행 확인 : `401-2`, `401-3`, `401-1`, `403-1` 응답이 078-1 과 같다.

### 079 액션 메서드 @Operation 점검

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2ccf7e2be36fa9d6c93cdb64a2f80e1f7631a73e)**
- **원인** : 액션 메서드를 추가하다 보면 `@Transactional` 이나 `@Operation` 을 빠뜨리기 쉽다. 주기적으로 모든 액션 메서드를 점검한다(128강).
- **작업**
  - 수정 : `@Operation(summary = ...)` 추가
    - `ApiV1MemberController` : 가입, 로그인, 로그아웃, 내 정보
    - `ApiV1AdmMemberController` : 다건 조회, 단건 조회
    - `ApiV1AdmPostController` : 전체 글 개수
- **설명**
  - 강사 저장소 128 커밋(128강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 점검 기준
    - `@Transactional` : DB 쓰기(생성·수정·삭제)가 하나라도 있으면 붙인다
    - `@Transactional(readOnly = true)` : DB 조회만 하면 붙인다
    - 붙이지 않음 : DB 를 쓰지 않을 때(로그아웃은 쿠키만 지운다)
    - `@Operation` : 모든 액션 메서드에 붙인다
  - 점검해 보니 `@Transactional` 은 모두 기준에 맞았고, 회원·관리자 컨트롤러의 `@Operation` 7개만 빠져 있었다.
  - 실행 확인 : `/v3/api-docs` 의 API 19개가 모두 `summary` 를 갖는다.

### 080 쓰지 않는 시큐리티 기능 끄기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6cf0707258d64effc883380d1df1083e8211ea12)**
- **원인** : 폼 로그인, 로그아웃 페이지, HTTP Basic 인증, 세션 관리는 화면을 그리는 서버(타임리프 등)를 위한 시큐리티 기능이다. 이 REST API 는 쓰지 않는다. 필수는 아니지만 쓰지 않는 기능은 명시적으로 꺼 두면 설정을 읽는 사람이 바로 알 수 있다(129강).
- **작업**
  - 수정 : `SecurityConfig` — `formLogin`, `logout`, `httpBasic`, `sessionManagement` 를 `AbstractHttpConfigurer::disable` 로 끈다
- **설명**
  - 강사 저장소 129 커밋(129강)과 같다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 실행 확인 (같은 요청을 바꾸기 전·후로 보냄)
    - `POST /logout` : 이전 `302`(시큐리티의 기본 로그아웃이 처리하고 리다이렉트) → 이후 `404`. 이 앱의 로그아웃은 `DELETE /api/v1/members/logout` 이다
    - `GET /login` : 전·후 모두 `404`. 058 에서 직접 `SecurityFilterChain` 을 등록한 뒤로 기본 로그인 페이지는 이미 없었다
    - `Authorization: Basic ...` : 전·후 모두 `401-2`(Bearer 형식 아님). 우리 필터가 먼저 거절한다
    - `Bearer user1` 로 내 정보 `200`, 인증 정보 없이 `401-1` 은 그대로다
  - 알려진 점 : 인증 정보 없이 보호된 API 를 부르면 이 단계 뒤에도 `Set-Cookie: JSESSIONID=...` 가 온다. 이 쿠키는 세션 관리가 아니라 시큐리티의 요청 캐시(로그인 뒤 돌아갈 요청을 세션에 저장)가 만든다. 참조도 이 부분은 그대로라 이 저장소도 바꾸지 않았다.

### 081-1 @WithUserDetails 적용 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afcb2b7719ffb895cea9fd7005ac332284b32d75)**
- **원인** : 인증 과정 자체를 시험하지 않는 테스트도 매번 회원을 찾고 apiKey 를 꺼내 `Authorization` 헤더를 붙인다. 스프링 시큐리티 테스트의 `@WithUserDetails("아이디")` 를 쓰면 테스트가 그 회원으로 인증된 상태로 시작한다(130강).
- **작업**
  - 수정 : 관리자 회원 다건조회 테스트 `t1` — `@WithUserDetails("admin")` 을 붙이고, 회원 조회·apiKey·`Authorization` 헤더 코드 삭제
- **설명**
  - 강사 저장소 130 커밋(130강)과 같다. 먼저 테스트 하나에만 적용해 본다.
  - 실패 이유 : `@WithUserDetails` 는 `UserDetailsService` 빈으로 회원을 불러와 시큐리티 컨텍스트에 넣는다. 이 앱은 그 구현체를 만들지 않아, 스프링부트가 기본으로 만든 메모리 사용자 저장소에서 `admin` 을 찾다가 `UsernameNotFoundException: user not found` 가 난다. 테스트는 `Unable to create SecurityContext using @WithUserDetails(... value="admin")` 로 실패한다. 강의가 보여 주는 중간 단계라 (실패) 로 커밋한다. (결정 사항 19)

### 081-2 UserDetailsService 구현

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c9cc7f4dc4c5512e791db23d9e6fb4dee2184e5c)**
- **원인** : `@WithUserDetails` 가 회원을 불러올 `UserDetailsService` 구현체가 없다(130강).
- **작업**
  - 추가 : `CustomUserDetailsService` — `loadUserByUsername(username)` 이 `MemberService.findByUsername` 으로 회원을 찾아 `SecurityUser`(id, username, 이름, 권한)로 돌려준다. 없으면 `UsernameNotFoundException`
  - 추가 : `Member.getAuthorities()` — 관리자면 `ROLE_ADMIN` 을 담은 권한 목록
  - 수정 : `CustomAuthenticationFilter` — 필터 안에서 만들던 권한 목록(069)을 `member.getAuthorities()` 로 바꿈
- **설명**
  - 강사 저장소 130-2 커밋(130강)과 같다. 081-1 의 테스트가 통과하고, 모든 테스트(53개)가 통과한다.
  - 권한을 정하는 규칙이 `Member` 한 곳에 모였다. 필터와 `CustomUserDetailsService` 가 같은 규칙을 쓴다.
  - REST API 에서는 우리 필터가 인증을 직접 하므로, 실제 요청에서는 `UserDetailsService` 를 쓰지 않는다. 원래는 폼 로그인에서 아이디로 회원을 찾아 비밀번호를 비교하는 데 쓰인다. 이 앱에서는 `@WithUserDetails` 테스트를 위해 둔다.
  - 실행 확인
    - 앱 시작 로그의 `Using generated security password: ...` 가 사라졌다. 이 줄은 `UserDetailsService` 빈이 없을 때 스프링부트가 메모리 사용자(`user`)를 만들며 남기던 것이다. (081-1 상태 로그에는 1번, 이 단계 로그에는 0번)
    - `Bearer admin` 으로 관리자 회원 목록 `200`, 글 개수 `{"all":3}`, `Bearer user1` 로 관리자 API `403-1` 은 그대로다

### 081-3 나머지 테스트에 @WithUserDetails 적용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/35b1e7a9fe9613c6f623d19c95c2ccb62081a068)**
- **원인** : 081-2 로 `@WithUserDetails` 가 동작한다. 인증 과정 자체를 시험하지 않는 나머지 테스트에도 적용해 반복되는 인증 준비 코드를 없앤다(130강).
- **작업**
  - 수정 : 테스트 19개에 `@WithUserDetails("아이디")` 를 붙이고, 회원 조회·apiKey·`Authorization` 헤더 코드 삭제
    - 관리자 회원 : 다건조회 without permission(`user1`), 단건조회(`admin`), 단건조회 without permission(`user1`)
    - 회원 : 내 정보(`user1`)
    - 관리자 글 : count(`admin`), count without permission(`user1`)
    - 글 : 글 작성(`user2`), without title·without content·with wrong json syntax(`user1`), 글 수정·글 삭제(1번 글 작성자 `user1`), 작성자가 아닌 회원의 수정·삭제(`user2`)
    - 댓글 : 댓글 수정·삭제(1번 댓글 작성자 `user1`), 작성자가 아닌 회원의 수정·삭제(`user2`), 댓글 작성(`user2`)
  - 삭제 : 쓰지 않게 된 `Member` import(관리자 글·댓글 테스트)
- **설명**
  - 강사 저장소 130-3 커밋(130강)과 같은 규칙으로 바꿨다. 이 저장소의 테스트는 번호와 사용자가 참조와 달라 참조 변경을 그대로 적용할 수 없어 직접 바꿨다. 작성자가 아닌 회원은 참조의 `user3` 대신 지금까지처럼 `user2` 다. 이 저장소에만 있는 관리자 글 개수 `t2` 도 바꿨다. (결정 사항 19)
  - 그대로 둔 테스트 : apiKey·액세스 토큰·쿠키로 인증하는 과정 자체를 시험하는 테스트(내 정보 with apiKey Cookie, accessToken 우선, 재발급 등, 글 작성 with wrong apiKey 등)와 인증 정보 없는 요청 테스트. 이것들은 헤더·쿠키가 테스트의 내용이다.
  - 작성자 글·댓글 테스트는 작성자를 DB 에서 찾던 코드 대신 작성자 아이디를 직접 적는다. 1번 글과 1번 댓글의 작성자는 초기 데이터(`BaseInitData`)에서 `user1` 이다.
  - 모든 테스트(53개)가 통과한다.

### 082-1 쿠키 속성 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8170174102d85d2b38cd96351ecb3f5eb861aceb)**
- **원인** : 131강은 인증 쿠키에 `Secure`, `SameSite=Strict`, 만료 1년을 더한다. 강사 저장소에는 테스트가 없다. 이 저장소는 로그인 응답의 쿠키 속성을 먼저 테스트로 적는다. (결정 사항 19)
- **작업**
  - 수정 : 로그인 테스트 `t3` — `apiKey`, `accessToken` 쿠키 각각에 다음 검사를 추가
    - `getDomain()` 이 `localhost`
    - `getSecure()` 가 `true`
    - `getAttribute("SameSite")` 가 `Strict`
    - `getMaxAge()` 가 1년(`60 * 60 * 24 * 365` 초)
- **설명**
  - 실패 이유 : 지금 쿠키에는 도메인·Secure·SameSite·만료 설정이 없어 첫 검사에서 `expected: "localhost" but was: null` 로 실패한다.
  - 로그아웃 테스트 `t9` 의 `getMaxAge()` 가 `0`(쿠키 삭제)인 검사는 그대로 둔다. 값이 빈 쿠키는 계속 바로 삭제되어야 한다.

### 082-2 쿠키 Secure·SameSite·만료 1년

- **[링크](https://github.com/bin0421/NewSBB-6/commit/edae3fe23ecf757ddd87a38e138a72563c67334f)**
- **원인** : 082-1 테스트가 인증 쿠키의 도메인·Secure·SameSite·만료 1년을 요구한다(131강).
- **작업**
  - 수정 : `Rq.setCookie`
    - 추가 : `setDomain("localhost")`, `setSecure(true)`, `setAttribute("SameSite", "Strict")`
    - 만료 : 값이 비면 `setMaxAge(0)`(삭제), 아니면 `setMaxAge(60 * 60 * 24 * 365)`(1년)
- **설명**
  - 강사 저장소 131 커밋(131강)과 같다. 082-1 테스트가 통과하고, 모든 테스트(53개)가 통과한다.
  - `Secure` : HTTPS 요청에만 쿠키를 보낸다. 브라우저는 `localhost` 는 HTTP 라도 안전한 곳으로 봐서, 개발 중에도 쿠키가 동작한다.
  - `SameSite=Strict` : 다른 사이트에서 시작된 요청에는 쿠키를 보내지 않는다. CSRF 를 막는다(98강).
  - 만료 1년 : 이전에는 만료가 없어 브라우저를 닫으면 사라지는 세션 쿠키였다. 이제 브라우저를 닫아도 로그인이 유지된다. 액세스 토큰 자체는 JWT 안의 만료(20분)가 지나면 apiKey 로 재발급된다.
  - `Domain=localhost` 는 로컬 개발용 값이다. 실제 배포 때는 서비스 도메인으로 바꿔야 한다.
  - 실행 확인
    - 로그인 → `Set-Cookie: apiKey=...; Expires=...(1년 뒤); Max-Age=31536000; Domain=localhost; Path=/; Secure; HttpOnly; SameSite=Strict` (`accessToken` 도 같음)
    - 로그아웃 → `Set-Cookie: apiKey=; Expires=Thu, 01 Jan 1970 ...; Domain=localhost; Path=/; Secure; HttpOnly; SameSite=Strict` (지울 때도 같은 도메인·경로로 보내야 브라우저가 같은 쿠키로 보고 지운다)

### 083-1 CORS 사전 요청 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d4142dde6a961ca9378310fad1abd45d82bf8429)**
- **원인** : 브라우저는 다른 오리진(예: `http://localhost:3000` 의 프론트엔드)에서 JSON 을 POST 하기 전에 같은 주소로 `OPTIONS` 사전 요청(preflight)을 보낸다. 이 요청에는 인증 쿠키·헤더가 실리지 않는다. 지금 CORS 설정은 스프링 MVC 의 `WebMvcConfig` 에만 있고, 시큐리티는 그보다 앞에서 `/api/*/**` 의 인증되지 않은 요청을 막는다. 그래서 사전 요청이 401 로 막힌다. 강사 저장소에는 테스트가 없다. 이 저장소는 먼저 테스트로 적는다(132강, 결정 사항 19).
- **작업**
  - 추가 : 글 테스트 `t18`("글 작성 CORS 사전 요청, 허용된 오리진") — `Origin: http://localhost:3000`, `Access-Control-Request-Method: POST` 로 `OPTIONS /api/v1/posts` → `200`, `Access-Control-Allow-Origin: http://localhost:3000`, `Access-Control-Allow-Credentials: true`
  - 추가 : 글 테스트 `t19`("글 작성 CORS 사전 요청, 허용되지 않은 오리진") — `Origin: https://evil.example.com` → `403`, `Access-Control-Allow-Origin` 헤더 없음
- **설명**
  - 실패 이유 : 두 테스트 모두 시큐리티의 entry point 가 `401` 을 돌려줘 `Status expected:<200> but was:<401>`, `Status expected:<403> but was:<401>` 로 실패한다.
  - 실행 확인 (실제 서버)
    - 허용된 오리진의 `OPTIONS /api/v1/posts`(POST·GET 모두) → `401` / `401-1`. 브라우저는 사전 요청이 실패하면 본 요청을 보내지 않는다
    - 누구나 볼 수 있는 `GET /api/v1/posts/1` 에 `Origin: http://localhost:3000` 를 붙인 단순 요청 → `200` 과 `Access-Control-Allow-Origin` 헤더. 시큐리티를 통과한 요청에는 `WebMvcConfig` 의 CORS 설정이 적용된다

### 083-2 시큐리티 CORS 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/db8365b631081b20ee5f77771dd666052ecd99b3)**
- **원인** : CORS 는 시큐리티가 인증·인가를 보기 전에 처리해야 사전 요청이 막히지 않는다. CORS 설정을 시큐리티로 옮긴다(132강).
- **작업**
  - 수정 : `SecurityConfig`
    - `.cors(cors -> cors.configurationSource(corsConfigurationSource()))`
    - `corsConfigurationSource()` 빈 추가 — `/api/**` 에 허용 오리진 `https://cdpn.io`, `http://localhost:3000` / 메서드 `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS` / 헤더 모두 / 자격 증명(쿠키) 허용
  - 삭제 : `WebMvcConfig` (스프링 MVC 의 CORS 설정, 시큐리티 설정과 중복)
- **설명**
  - 강사 저장소 132 커밋(132강)과 같다. 083-1 테스트가 통과하고, 모든 테스트(55개)가 통과한다.
  - 시큐리티의 `CorsFilter` 가 필터 체인 앞쪽에서 사전 요청에 직접 응답한다. 사전 요청은 인증 필터나 `authorizeHttpRequests` 까지 가지 않는다.
  - 자격 증명을 허용(`allowCredentials(true)`)할 때는 오리진을 `*` 로 둘 수 없어 오리진을 하나씩 적는다.
  - 실행 확인 (실제 서버)
    - 허용된 오리진의 `OPTIONS /api/v1/posts`(POST) → `200`, `Access-Control-Allow-Origin: http://localhost:3000`, `Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS`, `Access-Control-Allow-Headers: Content-Type`, `Access-Control-Allow-Credentials: true`
    - 허용되지 않은 오리진 → `403` / 본문 `Invalid CORS request`
    - `GET /api/v1/posts/1` 단순 요청 → 083-1 때와 같이 `200` 과 CORS 헤더
