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
- **설명**
  - 역할 : 작업에서 바뀐 객체·메서드·파일이 각각 하는 일
  - 해결 : 그 역할로 원인이 어떻게 풀렸는지 (실패 단계는 "실패 이유")
  - 그림 : 요청 흐름·처리 순서·객체 관계·이전/이후 비교는 Mermaid 그림으로 보인다
  - 강사 저장소 : 대응하는 강사 저장소 커밋과 파일 (다르게 한 곳은 [NewSBB-6.txt](NewSBB-6.txt) 결정 사항 번호)

### 001 프로젝트 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7d2e0ac41a0122a4f4da6eb7585e9fe1c98eb476)**
- **원인** : 아무것도 없는 저장소에서 시작하므로 실행할 수 있는 스프링부트 프로젝트가 필요하다.
- **작업**
  - 추가 : Spring Initializr 뼈대 — `build.gradle.kts`(Spring Boot 4.2.0, Java 25, Spring Web MVC, Lombok, DevTools), `settings.gradle.kts`, Gradle Wrapper 9.8.2
  - 추가 : `BackApplication`, `BackApplicationTests`(`contextLoads`), `application.yaml`
  - 추가 : `.gitignore`, `.gitattributes`, `README.md`, `NewSBB-6.txt`
- **설명**
  - 역할
    - `build.gradle.kts` : Spring Boot 4.2.0·Java 25 로 빌드하고 Spring Web MVC, Lombok, DevTools 를 쓰게 한다.
    - `BackApplication` : 스프링부트 앱을 시작하는 진입점이다. `BackApplicationTests.contextLoads` 는 앱이 뜨는지만 확인한다.
    - `.gitattributes` : `gradlew` 는 LF, `*.bat` 는 CRLF, `*.jar` 는 바이너리로 고정해 Windows 에서도 줄바꿈이 섞이지 않게 한다.
  - 해결 : 빈 저장소에 실행할 수 있는 스프링부트 프로젝트 뼈대가 생긴다. 강사 커밋에 함께 들어간 로컬 DB 파일 `db_dev.mv.db` 는 넣지 않았다(강사 저장소는 002 에서 지운다).
  - 강사 저장소 : [001 커밋](https://github.com/jhs512/p-14181-2/commit/217794eac126a6f9c9ed3d495ea8e1ff6fc151d0) `build.gradle.kts` (결정 사항 4)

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
  - 역할
    - `ApiV1PostController`, `ApiV1PostCommentController` : 글·댓글의 조회·작성·수정·삭제 요청을 받아 `PostService` 로 처리한다. 인증을 붙일 대상이다.
    - `RsData(resultCode, msg, data)` : 모든 응답을 같은 모양으로 감싼다.
    - `ResponseAspect` : 컨트롤러가 돌려준 `RsData` 의 `resultCode` 앞자리(`201-1` → 201)를 HTTP 상태 코드로 정한다.
    - `GlobalExceptionHandler` : 컨트롤러에서 난 예외를 `RsData` 형식 오류 응답으로 바꾼다.
    - `BaseInitData` : 시작할 때 샘플 글 3개·댓글 5개를 만든다.
    - `application-test.yaml` : 테스트는 `test` 프로필(메모리 H2)에서 `@SpringBootTest` + `MockMvc` 로 돌고 `@Transactional` 로 테스트마다 롤백된다.
  - 해결 : 기반 프로젝트 [jhs512/p-14172-2](https://github.com/jhs512/p-14172-2) 태그 `068` 의 결과 트리(강사는 임시 브랜치에 병합 후 `--squash`)를 그대로 가져와 인증을 붙일 글·댓글 API 가 생긴다. description 만 `NewSBB` 로 바꾸고 Gradle Wrapper 는 001 의 9.8.2 를 유지한다. 글 9개, 댓글 5개 테스트가 통과한다.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant Ctrl as ApiV1PostController
      participant Asp as ResponseAspect
      C->>Ctrl: POST /api/v1/posts
      Ctrl-->>Asp: RsData 201-1
      Asp->>Asp: 앞자리 201 을 상태 코드로
      Asp-->>C: 201, resultCode·msg·data JSON
    ```
  - 강사 저장소 : [002 커밋](https://github.com/jhs512/p-14181-2/commit/4427c42191d3c341dc376879f9c0a6c9ba9f23b3) `ApiV1PostController.java`, `RsData.java`, `ResponseAspect.java` (결정 사항 2)

### 003 회원 엔티티와 샘플 회원 5명

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a63ae64844cb6facf6e2f1710be7b173b1d9ed7b)**
- **원인** : 인증은 "요청한 사람이 누구인지" 확인하는 일이다. 로그인하려면 회원가입으로 회원 정보가 먼저 등록돼 있어야 하고, 그러려면 회원 테이블이 있어야 한다.
- **작업**
  - 추가 : `Member` 엔티티(`username`, `password`, `nickname`), `MemberRepository`, `MemberService`(`count`, `join`)
  - 수정 : `BaseInitData`
    - 이전 : `work1()` 에서 샘플 글·댓글 생성
    - 이후 : `work1()` 샘플 회원 5명(system, admin, user1, user2, user3, 비밀번호 1234) / `work2()` 샘플 글·댓글 / `work3()` 빈 메서드
- **설명**
  - 역할
    - `Member` : 회원 한 명(`username`, `password`, `nickname`)을 저장하는 테이블이다.
    - `MemberRepository`, `MemberService` : 회원 수를 세고(`count`) 회원을 가입시킨다(`join`).
    - `BaseInitData` : `work1()` 이 샘플 회원 5명을 먼저 만들고 `work2()` 가 샘플 글·댓글을 만든다. 다음 단계에서 글·댓글 작성자로 회원을 쓰기 때문에 회원 → 글 순서다.
  - 해결 : 로그인·인증에 앞서 필요한 회원 테이블과 회원이 생긴다. 회원 id 는 생성 순서대로 system 1, admin 2, user1 3, user2 4, user3 5 이다. API 응답은 바뀌지 않으므로 테스트 없이 한 커밋으로 둔다. 아직 username 중복 검사가 없고 비밀번호도 평문이다(강의에서 뒤에 다룬다).
  - 강사 저장소 : [004 커밋](https://github.com/jhs512/p-14181-2/commit/96869e26b15c4ebe9b702640ab418dc7f6cca606) `Member.java`, `BaseInitData.java`

### 004-1 글·댓글 작성자 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afcbd6407d247d85bd617116a22a055e792a8893)**
- **원인** : 회원이 생겼지만 글·댓글은 누가 썼는지 모른다. 작성 API 로 만든 글·댓글에 작성자가 들어가야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`ApiV1PostControllerTest.t1`) — 작성된 글의 작성자 username 이 `user1` 인지 검사
  - 수정 : 댓글 작성 테스트(`ApiV1PostCommentControllerTest.t5`) — 작성된 댓글의 작성자 username 이 `user1` 인지 검사
- **설명**
  - 역할
    - 글 테스트 `t1` : 작성 API 로 만든 글을 서비스로 다시 읽어 작성자 username 이 `user1` 인지 확인한다.
    - 댓글 테스트 `t5` : 작성한 댓글의 작성자 username 이 `user1` 인지 확인한다.
    - 작성자는 아직 응답(DTO)에 없으므로 응답이 아니라 저장된 엔티티를 검사한다. 강의 5강은 인증 전이라 컨트롤러가 작성자를 `user1` 로 고정하므로 `user1` 을 기대한다.
  - 실패 이유 : `Post`, `PostComment` 에 `getAuthor()` 가 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 : 테스트 없음, 구현은 [005 커밋](https://github.com/jhs512/p-14181-2/commit/613f80ea487f6494ade8e284c7927ba02755c164)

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
  - 역할
    - `Post.author`, `PostComment.author` : 글·댓글을 쓴 회원을 가리킨다. `LAZY` 라서 글·댓글을 읽을 때 회원까지 조회하지 않고 작성자를 실제로 쓸 때 조회한다.
    - 생성 메서드(`new Post`, `addComment`, `write`, `writeComment`) : 작성자 없이는 글·댓글을 만들 수 없게 한다.
    - `MemberService.findByUsername` : username 으로 회원을 찾는다.
    - 글·댓글 작성 컨트롤러 : 아직 요청자를 알 방법이 없어 `user1` 을 임시 작성자로 지정한다. 다음 단계들에서 요청자를 확인하는 방법을 차례로 바꾼다.
    - `BaseInitData.work2()` : 샘플 글·댓글마다 작성자를 정한다.
  - 해결 : 저장된 글·댓글에 작성자가 생겨 004-1 테스트가 통과한다.

    ```mermaid
    classDiagram
      class Member {
        username
        nickname
      }
      class Post {
        title
        content
      }
      class PostComment {
        content
      }
      Post "*" --> "1" Member : author
      PostComment "*" --> "1" Member : author
      Post "1" --> "*" PostComment : comments
    ```
  - 강사 저장소 : [005 커밋](https://github.com/jhs512/p-14181-2/commit/613f80ea487f6494ade8e284c7927ba02755c164) `Post.java`, `PostComment.java`, `ApiV1PostController.java`

### 005-1 글 응답 작성자 정보 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afe04afe1b381f34eba7ea6a93d4566283d923fe)**
- **원인** : 작성자가 저장되지만 글 응답에는 작성자가 없어 API 를 쓰는 쪽(프론트엔드)이 누가 쓴 글인지 알 수 없다. 응답 스펙이 바뀌므로 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 작성·단건조회·다건조회 테스트(`t1`, `t4`, `t5`) — 응답의 `authorId`, `authorName` 이 작성자의 id·이름과 같은지 검사
- **설명**
  - 역할
    - 글 테스트 `t1`, `t4`, `t5` : 작성·단건조회·다건조회 응답의 `authorId`, `authorName` 이 작성자의 id·이름과 같은지 확인한다.
    - 작성자 엔티티를 통째로 넣지 않고 id 와 이름만 기대한다. DTO 에는 꼭 필요한 데이터만 담는다(최소 공개 원칙, 8강). 회원을 통째로 내보내면 비밀번호 같은 정보까지 나갈 수 있다.
  - 실패 이유 : 작성자 이름을 돌려줄 `Member.getName()` 이 없어 테스트 컴파일이 실패한다. (`cannot find symbol`)
  - 강사 저장소 : [007 커밋](https://github.com/jhs512/p-14181-2/commit/745b625dc1556bd9fa55b30d9fbb6ff3aca82b18) 일부 `ApiV1PostControllerTest.java` (결정 사항 6)

### 005-2 글 응답에 작성자 번호·이름 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/178c4bd034949342eb073fec4c0f2f42273ae50f)**
- **원인** : 005-1 테스트가 글 응답에 `authorId`, `authorName` 을 요구한다.
- **작업**
  - 추가 : `Member.getName()` — `nickname` 을 돌려준다
  - 수정 : `PostDto`
    - 이전 : `id, createDate, modifyDate, title, content`
    - 이후 : `id, createDate, modifyDate, authorId, authorName, title, content`
- **설명**
  - 역할
    - `Member.getName()` : 응답에 내보낼 회원 이름으로 `nickname` 을 돌려준다. 응답에서는 `name` 이라는 이름을 쓰고, 실제로 어떤 필드를 쓸지는 회원 엔티티 안에서만 정한다.
    - `PostDto` : 글 응답에 작성자의 `authorId`, `authorName` 을 담는다. DTO 를 만들 때 `post.getAuthor().getName()` 을 호출하는 순간 `LAZY` 작성자를 조회하며, 컨트롤러 메서드가 `@Transactional` 이라 이 시점에 조회할 수 있다.
  - 해결 : 글 응답만 보고도 누가 쓴 글인지 알 수 있어 005-1 테스트가 통과한다. 실행 확인 : `GET /api/v1/posts/3` → `"authorId":4,"authorName":"유저2"`
  - 강사 저장소 : [006 커밋](https://github.com/jhs512/p-14181-2/commit/e2afbc4b288aa7b93115ecbda4fb989339688f5f) `Member.java`, `PostDto.java`

### 005-3 댓글 응답 작성자·글 번호 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8e5a1737f51da844af7b2fb11149eededbe4e639)**
- **원인** : 댓글 응답에도 작성자가 없고, 댓글만 따로 받았을 때 어느 글의 댓글인지도 알 수 없다. 응답 스펙을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 댓글 단건조회·다건조회·작성 테스트(`t1`, `t2`, `t5`) — 응답의 `authorId`, `authorName`, `postId` 검사
- **설명**
  - 역할
    - 댓글 테스트 `t1`, `t2`, `t5` : 단건조회·다건조회·작성 응답에 `authorId`, `authorName`, `postId` 가 있는지 확인한다.
    - 글은 id(`postId`)만 기대한다. 글 제목·내용까지 넣으면 댓글 응답이 커지고, 필요하면 글 API 로 따로 조회하면 된다(8강).
  - 실패 이유 : 컴파일은 되지만 댓글 응답에 해당 필드가 없어 세 테스트가 `No value at JSON path "$.authorId"` 로 실패한다.
  - 강사 저장소 : [007 커밋](https://github.com/jhs512/p-14181-2/commit/745b625dc1556bd9fa55b30d9fbb6ff3aca82b18) 일부 `ApiV1PostCommentControllerTest.java` (결정 사항 6)

### 005-4 댓글 응답에 작성자 번호·이름과 글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d5a67e1d43371bec9cfaa2eb97671a79c2d14910)**
- **원인** : 005-3 테스트가 댓글 응답에 `authorId`, `authorName`, `postId` 를 요구한다.
- **작업**
  - 수정 : `PostCommentDto`
    - 이전 : `id, createDate, modifyDate, content`
    - 이후 : `id, createDate, modifyDate, authorId, authorName, postId, content`
- **설명**
  - 역할
    - `PostCommentDto` : 댓글 응답에 작성자의 `authorId`, `authorName` 과 어느 글의 댓글인지 알리는 `postId` 를 담는다.
  - 해결 : 댓글만 따로 받아도 작성자와 글을 알 수 있어 005-3 테스트가 통과한다. 실행 확인 : `GET /api/v1/posts/2/comments/4` → `"authorId":5,"authorName":"유저3","postId":2` (8강의 "적당한 DTO 결과" 예시와 같은 모양)
  - 강사 저장소 : [006-2 커밋](https://github.com/jhs512/p-14181-2/commit/1f4e6c7fb0f3a74ca3eed01296fc246ca90bd14d) `PostCommentDto.java`

### 006-1 글 작성 username 파라미터 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/81f63c80cc0ec801f6257ffd8eef4be9d4de5a87)**
- **원인** : 글 작성자가 `user1` 로 고정돼 있어 누가 요청해도 user1 의 글이 된다. 요청에 "나는 누구다"라는 정보(신분증)를 담아 보내게 해야 한다. 먼저 username 파라미터로 작성자를 정하는 테스트를 적는다.
- **작업**
  - 수정 : 글 작성 테스트(`t1`)
    - 이전 : `POST /api/v1/posts`, 작성자 `user1` 기대
    - 이후 : `POST /api/v1/posts?username=user2`, 작성자 `user2` 기대
- **설명**
  - 역할
    - 글 테스트 `t1` : `?username=user2` 로 작성하면 작성자가 `user2` 가 되는지 확인한다. 고정 작성자와 같은 user1 이면 구현 전에도 통과하므로 user2 로 파라미터가 실제로 쓰이는지 본다.
  - 실패 이유 : 컨트롤러가 아직 `username` 파라미터를 받지 않고 작성자를 user1 로 고정하므로 `expected: "user2" but was: "user1"` 로 실패한다.
  - 강사 저장소 : 테스트는 구현과 함께 [009 커밋](https://github.com/jhs512/p-14181-2/commit/0980beb02cdf323c420dd48b5f3b266713d67043) `ApiV1PostControllerTest.java` (결정 사항 6)

### 006-2 글 작성 username 파라미터로 작성자 지정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bc92e45e510aa8c4543b5e4db1ab3ffe136d2194)**
- **원인** : 006-1 테스트가 `username` 파라미터로 작성자를 정하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody)` — 작성자 `user1` 고정
    - 이후 : `write(reqBody, @NotBlank @Size(min = 2, max = 30) String username)` — `memberService.findByUsername(username)` 으로 작성자 지정
  - 추가 : `ApiV1PostController` 에 `@Validated`
- **설명**
  - 역할
    - `ApiV1PostController.write` 의 `username` 매개변수 : `@RequestParam` 없는 단순 타입이라 같은 이름의 요청 파라미터(`?username=`)로 채워지고, 없으면 `null` 이다. 이 값으로 찾은 회원이 작성자가 된다.
    - `@Validated` : 매개변수에 붙인 `@NotBlank`, `@Size` 를 메서드 호출 전에 검사하게 한다. 어기면 `ConstraintViolationException` 을 던진다.
  - 해결 : 요청이 "나는 누구다"를 담아 보내고 그 회원이 작성자가 되어 006-1 테스트가 통과한다. 실행 확인 : `?username=user2` 로 작성하면 `"authorId":4,"authorName":"유저2"`. 남은 문제 : `username` 없이 보내면 처리하는 곳이 없어 500 이 나오고(006-3, 006-4), 다른 사람의 username 만 알면 그 사람인 척(사칭) 글을 쓸 수 있다.

    ```mermaid
    flowchart LR
      A["POST /api/v1/posts?username=user2"] --> B["@Validated 매개변수 검사"]
      B -->|"username 없음"| C["ConstraintViolationException, 500"]
      B -->|"통과"| D["findByUsername"]
      D --> E["user2 를 작성자로 글 저장"]
    ```
  - 강사 저장소 : [009 커밋](https://github.com/jhs512/p-14181-2/commit/0980beb02cdf323c420dd48b5f3b266713d67043) `ApiV1PostController.java`

### 006-3 username 누락 응답 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0a88d62df5d9528a5c2fa50a8bece44e7b438e58)**
- **원인** : `username` 없이 글을 쓰면 파라미터 검사에서 `ConstraintViolationException` 이 나지만, 처리하는 곳이 없어 500 이 나간다. 본문 검사 실패(`400-1`)와 같은 형식의 응답을 테스트로 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t10`("글 작성, without username") — 400, `400-1`, `username-NotBlank-must not be blank` 기대
- **설명**
  - 역할
    - 글 테스트 `t10` : `username` 없이 작성하면 400, `400-1`, `username-NotBlank-must not be blank` 응답이 오는지 확인한다. 메시지는 본문 검사 실패와 같은 `필드-검사이름-기본메시지` 형식이다. (예: `title-NotBlank-must not be blank`)
  - 실패 이유 : 예외가 처리되지 않고 그대로 올라와 `ServletException: ... ConstraintViolationException: write.username: must not be blank` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [009-2 커밋](https://github.com/jhs512/p-14181-2/commit/130041855faafe1134c09e5c5520bf6aa5bc8d3c)

### 006-4 파라미터 검증 실패 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3957047a993053c745f382c232b614b7eafdb8bb)**
- **원인** : 006-3 테스트가 파라미터 검사 실패를 400 응답으로 바꾸라고 요구한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(ConstraintViolationException)` — 400, `400-1`, 위반 내용을 `필드-검사이름-메시지` 로 정렬해 줄바꿈으로 연결
- **설명**
  - 역할
    - `GlobalExceptionHandler.handle(ConstraintViolationException)` : 파라미터 검사 실패를 본문 검사 실패와 같은 400 / `400-1` 응답으로 바꾼다. 위반마다 `필드-검사이름-메시지` 를 만들고 정렬해 줄바꿈으로 잇는다.
  - 해결 : `username` 이 빠진 요청도 500 대신 정해진 형식의 400 으로 응답해 006-3 테스트가 통과한다. 기본 메시지는 실행 환경의 언어를 따라, 테스트에서는 `must not be blank`, 한국어 환경 실행 확인에서는 `400` / `"msg":"username-NotBlank-공백일 수 없습니다"` 이다.

    ```mermaid
    flowchart LR
      A["위반 경로 write.username"] -->|"메서드 이름 뒤"| B["username"]
      C["메시지 템플릿 jakarta.validation.constraints.NotBlank.message"] -->|"점으로 나눠 끝에서 두 번째"| D["NotBlank"]
      E["기본 메시지"] --> F["must not be blank"]
      B --> G["username-NotBlank-must not be blank"]
      D --> G
      F --> G
    ```
  - 강사 저장소 : [009-2 커밋](https://github.com/jhs512/p-14181-2/commit/130041855faafe1134c09e5c5520bf6aa5bc8d3c) `GlobalExceptionHandler.java`

### 007-1 틀린 비밀번호 거부 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b5f81304dfdccd80889f62d190fc3226f2530d37)**
- **원인** : username 만으로는 다른 사람인 척 글을 쓸 수 있다(사칭). 본인만 아는 비밀번호까지 받아 맞을 때만 글을 쓰게 해야 한다. 틀린 비밀번호를 거부하는 테스트를 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t11`("글 작성, with wrong password") — 틀린 비밀번호로 요청하면 "비밀번호가 일치하지 않습니다." 예외로 요청이 실패해야 한다
  - 수정 : 글 작성 테스트(`t1`) — `?username=user2&password=1234`
  - 수정 : username 누락 테스트(`t10`) — `?password=1234` 를 붙여 username 만 빠진 경우를 검사
- **설명**
  - 역할
    - 글 테스트 `t11` : 틀린 비밀번호로 작성하면 "비밀번호가 일치하지 않습니다." 예외로 요청이 실패하는지 확인한다. 이 단계의 구현(10강)은 예외를 응답으로 바꾸지 않으므로(500) 응답이 아니라 `mvc.perform` 이 예외로 끝나는지를 본다. 응답 형식은 008 에서 다룬다.
    - 글 테스트 `t1` : 맞는 username·password 로 작성되는지 확인한다.
    - 글 테스트 `t10` : 비밀번호를 붙여 username 누락만 확인한다. 다음 단계에서 `password` 도 필수가 되면 둘 다 빠진 요청은 두 줄 메시지가 되기 때문이다.
  - 실패 이유 : 아직 비밀번호를 검사하지 않아 글이 그대로 작성되므로 `Expecting code to raise a throwable` 로 실패한다.
  - 강사 저장소 : 테스트는 구현과 함께 [010 커밋](https://github.com/jhs512/p-14181-2/commit/8eb7469928075c69cb644b6efc63ab96e61eb717) `ApiV1PostControllerTest.java`

### 007-2 비밀번호 파라미터로 사칭 방지

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9348e3eac6ab1aad5c5218e3d59daa6a334ef03e)**
- **원인** : 007-1 테스트가 틀린 비밀번호로 쓴 글을 거부하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody, username)`
    - 이후 : `write(reqBody, username, @NotBlank @Size(min = 2, max = 30) String password)` — 회원의 비밀번호와 다르면 `IllegalArgumentException("비밀번호가 일치하지 않습니다.")`
- **설명**
  - 역할
    - `ApiV1PostController.write` 의 `password` 매개변수 : 찾은 회원의 비밀번호와 비교해, 다르면 `IllegalArgumentException("비밀번호가 일치하지 않습니다.")` 으로 작성을 막는다.
  - 해결 : 다른 사람의 비밀번호를 모르면 그 사람인 척 글을 쓸 수 없어 007-1 테스트가 통과한다. 남은 문제 : 실패 응답이 통일되지 않고(아래 그림, 실행 확인 값), 요청마다 username·password 를 보내고 클라이언트가 그것을 저장해 둬야 한다.

    ```mermaid
    flowchart LR
      A["POST ?username=..&password=.."] --> B["findByUsername"]
      B -->|"없는 회원"| C["404, 404-1 NoSuchElementException"]
      B -->|"있음"| D["비밀번호 비교"]
      D -->|"틀림"| E["500 스프링 기본 오류, RsData 아님"]
      D -->|"맞음"| F["201, 201-1"]
    ```
  - 강사 저장소 : [010 커밋](https://github.com/jhs512/p-14181-2/commit/8eb7469928075c69cb644b6efc63ab96e61eb717) `ApiV1PostController.java`

### 008-1 인증 실패 401 응답 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ab1ab5e94a2cc2a15aa22030fd872970c43c8298)**
- **원인** : 인증에 실패했을 때 응답이 경우마다 다르다. 틀린 비밀번호는 500(스프링 기본 오류), 없는 회원은 404 `404-1` 이다. 둘 다 "인증 실패"이므로 같은 형식(`RsData`)과 401 상태 코드로 응답하게 테스트를 먼저 적는다.
- **작업**
  - 수정 : 틀린 비밀번호 테스트(`t11`)
    - 이전 : 예외로 요청이 실패하는지 검사
    - 이후 : 401, `401-2`, "비밀번호가 일치하지 않습니다." 응답 검사
  - 추가 : 없는 회원 테스트 `t12`("글 작성, with wrong username") — 401, `401-1`, "존재하지 않는 회원입니다." 응답 검사
- **설명**
  - 역할
    - 글 테스트 `t11` : 틀린 비밀번호면 401, `401-2`, "비밀번호가 일치하지 않습니다." 응답이 오는지 확인한다.
    - 글 테스트 `t12` : 없는 회원이면 401, `401-1`, "존재하지 않는 회원입니다." 응답이 오는지 확인한다.
    - 두 실패를 모두 "인증 실패"로 보고 같은 형식(`RsData`)과 401 로 기대한다. 기대값은 강사 저장소 11강 커밋의 값이며, 11강의 세 커밋(008-2\~008-4)이 모두 들어가야 통과한다.
  - 실패 이유 : `t11` 은 `IllegalArgumentException` 이 처리되지 않아 `ServletException` 으로, `t12` 는 `Status expected:<401> but was:<404>` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [011 커밋](https://github.com/jhs512/p-14181-2/commit/166a561fcf7584bd32a8a17b205b4ad37059185b), [011-2 커밋](https://github.com/jhs512/p-14181-2/commit/6fbf71ac7af31a9615499695d201e097fcb49a52), [011-3 커밋](https://github.com/jhs512/p-14181-2/commit/2886a9b3323e9d09ade2bc9b11992208c3085a5f)

### 008-2 resultCode 를 담는 서비스 예외 도입 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/23aa056c4ea93295a2148ffda6341b39aff13dd9)**
- **원인** : 인증 실패를 같은 형식으로 응답하려면, 예외가 `resultCode` 와 메시지를 함께 실어 날라야 한다. `IllegalArgumentException`, `NoSuchElementException` 은 메시지 하나만 담을 수 있다.
- **작업**
  - 추가 : `ServiceException(resultCode, msg)` — `getRsData()` 로 `RsData` 를 만든다
  - 수정 : `ApiV1PostController.write`
    - 이전 : 없는 회원 `findByUsername(username).get()`, 틀린 비밀번호 `IllegalArgumentException`
    - 이후 : 없는 회원 `ServiceException("401-1", "존재하지 않는 회원입니다.")`, 틀린 비밀번호 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")`
- **설명**
  - 역할
    - `ServiceException(resultCode, msg)` : 실패 이유마다 다른 `resultCode` 와 메시지를 함께 실어 나르고, `getRsData()` 로 그대로 응답 본문(`RsData`)을 만든다. 코드 앞자리는 HTTP 상태 코드로 쓸 수 있다(12강).
    - `ApiV1PostController.write` : 없는 회원은 `401-1`, 틀린 비밀번호는 `401-2` 서비스 예외로 알린다.
  - 실패 이유 : 두 경우 모두 `ServiceException` 을 던지지만 아직 이 예외를 응답으로 바꾸는 곳이 없어 `ServletException: ... ServiceException: 401-2 : 비밀번호가 일치하지 않습니다.` 로 실패한다.
  - 강사 저장소 : [011 커밋](https://github.com/jhs512/p-14181-2/commit/166a561fcf7584bd32a8a17b205b4ad37059185b) `ServiceException.java`, `ApiV1PostController.java`

### 008-3 서비스 예외 응답 처리 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/efae2b9ebb54f6df65e73fc1af8a0c2d41acd305)**
- **원인** : `ServiceException` 이 처리되지 않고 그대로 올라와 요청이 실패한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(ServiceException)` — `ex.getRsData()` 를 본문으로, 상태 코드는 `BAD_REQUEST` 로 응답
- **설명**
  - 역할
    - `GlobalExceptionHandler.handle(ServiceException)` : 서비스 예외의 `RsData` 를 응답 본문으로 돌려준다. 상태 코드는 아직 `BAD_REQUEST`(400) 고정이다.
  - 실패 이유 : 본문(`401-1`, `401-2` 와 메시지)은 맞게 나오지만 상태 코드가 400 이라 `Status expected:<401> but was:<400>` 로 실패한다. 정상 응답의 상태 코드를 맞추는 `ResponseAspect` 는 컨트롤러의 요청 매핑 메서드에만 걸리므로 `@ControllerAdvice` 의 예외 처리 메서드에는 적용되지 않는다.
  - 강사 저장소 : [011-2 커밋](https://github.com/jhs512/p-14181-2/commit/6fbf71ac7af31a9615499695d201e097fcb49a52) `GlobalExceptionHandler.java`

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
  - 역할
    - `GlobalExceptionHandler.handle(ServiceException)` : `RsData` 가 `resultCode` 앞자리로 계산해 둔 `statusCode`(`401-2` → 401)로 `response.setStatus` 를 직접 정한다. 같은 401 안에서 실패 이유는 `401-1`, `401-2` 로 구분한다.
    - `@RestControllerAdvice` : `@ControllerAdvice` + `@ResponseBody` 라서 `ResponseEntity` 로 감싸지 않고 돌려준 `RsData` 도 JSON 본문이 된다.
  - 해결 : 틀린 비밀번호 → `401` / `401-2`, 없는 회원 → `401` / `401-1` 로 두 인증 실패가 같은 형식으로 나가 008-1 테스트가 통과한다. 남은 문제 : 요청마다 username·password 를 보내고 클라이언트가 저장해 둬야 하며, 개인정보가 매 요청 네트워크로 오간다(13강 총정리).

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant Ctrl as ApiV1PostController
      participant H as GlobalExceptionHandler
      C->>Ctrl: POST /api/v1/posts, 틀린 비밀번호
      Ctrl->>H: ServiceException 401-2
      H->>H: response.setStatus(401)
      H-->>C: 401, resultCode 401-2, 비밀번호가 일치하지 않습니다.
    ```
  - 강사 저장소 : [011-3 커밋](https://github.com/jhs512/p-14181-2/commit/2886a9b3323e9d09ade2bc9b11992208c3085a5f) `GlobalExceptionHandler.java`

### 009-1 회원 apiKey 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cc036ed5856960f8c64f1d11f78cb57fcb4b68db)**
- **원인** : username·password 를 매 요청에 보내고 클라이언트에 저장해 두는 것은 보안상 좋지 않다(13강). 그 대신 쓸 인증 정보로 회원마다 고유한 apiKey 가 필요하다. 회원에게 apiKey 가 발급되는지 먼저 테스트로 적는다.
- **작업**
  - 추가 : `MemberServiceTest`
    - `t1` 샘플 회원 5명의 apiKey 가 비어 있지 않고 서로 다른지 검사
    - `t2` 새로 가입한 회원에게도 apiKey 가 발급되는지 검사
- **설명**
  - 역할
    - `MemberServiceTest.t1` : 샘플 회원 5명의 apiKey 가 비어 있지 않고 서로 다른지 확인한다. apiKey 는 회원을 구분하는 신분증이라 회원마다 달라야 한다.
    - `MemberServiceTest.t2` : 새로 가입한 회원에게도 apiKey 가 발급되는지 확인한다.
    - 회원 서비스만 검사하므로 `MockMvc` 없이 `@SpringBootTest` + `test` 프로필로 돈다.
  - 실패 이유 : `Member.getApiKey()` 가 없어 테스트 컴파일이 실패한다. (`invalid method reference`, `cannot find symbol`)
  - 강사 저장소 : 테스트 없음, 구현은 [014 커밋](https://github.com/jhs512/p-14181-2/commit/4aea6ec5c40450cf0ca6817a6c965a6b4e2508b0)

### 009-2 회원 apiKey 추가와 유니크 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2d351f401e76a37602235571da57da9b91d7f877)**
- **원인** : 009-1 테스트가 회원마다 서로 다른 apiKey 를 요구한다.
- **작업**
  - 추가 : `Member.apiKey` — `@Column(unique = true)`, 생성자에서 `UUID.randomUUID().toString()` 으로 발급
  - 수정 : `Member.username` 에 `@Column(unique = true)`
- **설명**
  - 역할
    - `Member.apiKey` : 회원이 만들어질 때 `UUID.randomUUID()` 로 발급되는 신분증이다. 36자 무작위 문자열이라 사실상 겹치지 않고 추측하기 어렵다. 그래도 DB 유니크 제약으로 같은 값을 막는다.
    - `Member.username` 의 유니크 제약 : 로그인·인증에 쓰는 값이 겹치지 않게 DB 에서 막는다. (4강에서 미룬 중복 검사의 DB 쪽 안전장치)
  - 해결 : 모든 회원이 서로 다른 apiKey 를 가져 009-1 테스트가 통과한다. 실행 확인 : 시작 로그의 DDL 에 `api_key varchar(255)` 와 `unique (api_key)`, `unique (username)` 제약이 생긴다. 주의 : 이전 단계의 `db_dev.mv.db` 가 남아 있으면 `ddl-auto: update` 가 기존 회원의 apiKey 를 비워 둔 채 컬럼만 더하므로 로컬 DB 파일을 지우고 다시 실행한다.
  - 강사 저장소 : [014 커밋](https://github.com/jhs512/p-14181-2/commit/4aea6ec5c40450cf0ca6817a6c965a6b4e2508b0) `Member.java`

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
  - 역할
    - 글 테스트 `t1` : user2 의 apiKey 를 서비스로 읽어 `?apiKey=` 로 작성하면 user2 가 작성자가 되는지 확인한다.
    - 글 테스트 `t10` : apiKey 없이 작성하면 `apiKey-NotBlank-must not be blank` 로 거부되는지 확인한다.
    - 글 테스트 `t11` : 어느 회원에게도 없는 무작위 UUID 로 작성하면 401, `401-1`, "존재하지 않는 apiKey 입니다." 인지 확인한다. UUID 를 쓰는 이유는 길이 검사(30\~50자)를 통과해야 회원 조회까지 가기 때문이다.
    - 없는 username 테스트(`t12`)는 username 을 더 받지 않으므로 없어진다.
  - 실패 이유 : 컨트롤러가 아직 `username`, `password` 를 요구하므로 `t1`·`t11` 은 400 이, `t10` 은 `password-NotBlank-... / username-NotBlank-...` 메시지가 나와 실패한다.
  - 강사 저장소 : [015 커밋](https://github.com/jhs512/p-14181-2/commit/3ffaf596c1924044f5b94f58c9bce7e9e608ade0) 일부 `ApiV1PostControllerTest.java` (결정 사항 6)

### 010-2 apiKey 파라미터로 글 작성 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ce7642315d2880d6adca135ef6d0935aac043836)**
- **원인** : 010-1 테스트가 글 작성 시 apiKey 로 작성자를 확인하라고 요구한다.
- **작업**
  - 추가 : `MemberRepository.findByApiKey`, `MemberService.findByApiKey`
  - 수정 : `ApiV1PostController.write`
    - 이전 : `write(reqBody, username, password)` — 없는 회원 `401-1`, 틀린 비밀번호 `401-2`
    - 이후 : `write(reqBody, @NotBlank @Size(min = 30, max = 50) String apiKey)` — 없는 apiKey 면 `ServiceException("401-1", "존재하지 않는 apiKey 입니다.")`
- **설명**
  - 역할
    - `MemberService.findByApiKey` : apiKey 로 회원을 찾는다.
    - `ApiV1PostController.write` 의 `apiKey` 매개변수 : apiKey 하나로 "누구인지"와 "본인인지"를 함께 증명한다. 회원마다 다른 추측하기 어려운 값이라 비밀번호 비교가 따로 필요 없고, 없는 키면 `401-1` 로 거부한다.
  - 해결 : 요청마다 username·password 대신 apiKey 를 보내고 클라이언트도 apiKey 만 저장한다. apiKey 가 새도 비밀번호가 새는 것보다는 피해가 작다. 010-1 테스트를 포함해 모든 테스트(글 11개, 댓글 5개, 회원 2개)가 통과한다. 실행 확인 : user2 의 apiKey(H2 DB 에서 읽음) → `201` / `"authorName":"유저2"`, 없는 apiKey → `401` / `401-1`, apiKey 없이(예전 방식 `?username=user2&password=1234` 포함) → `400` / `apiKey-NotBlank-...`. 남은 문제 : apiKey 를 빼앗기면 여전히 사칭할 수 있고(피해 규모가 작아졌을 뿐, 16강), 사용자는 apiKey 를 외워 쓸 수 없다(17강, 로그인으로 apiKey 를 받는 구조로 바꾼다).

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant Ctrl as ApiV1PostController
      participant S as MemberService
      C->>Ctrl: POST /api/v1/posts?apiKey=키
      Ctrl->>S: findByApiKey(키)
      alt 회원 있음
        S-->>Ctrl: Member
        Ctrl-->>C: 201, 그 회원이 작성자
      else 없음
        Ctrl-->>C: 401, 401-1 존재하지 않는 apiKey 입니다.
      end
    ```
  - 강사 저장소 : [015 커밋](https://github.com/jhs512/p-14181-2/commit/3ffaf596c1924044f5b94f58c9bce7e9e608ade0) `ApiV1PostController.java`, `MemberService.java`

### 011-1 회원가입 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/845b7f30dbbd9f91aa11e3854059c1acb49e103e)**
- **원인** : apiKey 는 외워 쓸 수 없으므로(17강), 사용자가 username·password 로 로그인하면 apiKey 를 받는 구조가 필요하다. 로그인에 앞서 회원을 등록하는 회원가입 API 를 먼저 테스트로 적는다.
- **작업**
  - 추가 : 빈 `ApiV1MemberController`(`/api/v1/members`)
  - 추가 : `ApiV1MemberControllerTest`
    - `t1` 회원가입 — 201, `201-1`, "무명님 환영합니다. 회원가입이 완료되었습니다.", 응답 `data` 에 회원 id·날짜·이름
    - `t2` 이미 존재하는 아이디(`user1`)로 가입 — 409, `409-1`, "이미 존재하는 아이디입니다."
- **설명**
  - 역할
    - `ApiV1MemberControllerTest.t1` : 회원가입하면 201, `201-1`, 환영 메시지와 함께 `data` 에 회원 id·날짜·이름이 오는지 확인한다.
    - `ApiV1MemberControllerTest.t2` : 이미 있는 아이디(`user1`)로 가입하면 409, `409-1`, "이미 존재하는 아이디입니다." 인지 확인한다. 참조에 없는 테스트로, 참조 018-2 구현의 동작을 확인한다.
    - 빈 `ApiV1MemberController` : 테스트가 `handlerType(ApiV1MemberController.class)` 를 쓰므로 컴파일만 되게 한다. (참조와 같음)
  - 실패 이유 : 가입 메서드가 없어 `POST /api/v1/members` 를 처리할 곳이 없다. `t1` 은 가입된 회원이 없어 `NoSuchElementException: No value present`, `t2` 는 요청이 정적 리소스 처리기로 넘어가 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [018 커밋](https://github.com/jhs512/p-14181-2/commit/603adc511c673edaece2db92bccee179abe0bf16) `ApiV1MemberControllerTest.java`, `ApiV1MemberController.java` (결정 사항 10)

### 011-2 회원가입

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9020172e8fa24bc3534f8fe11adedc3e5fff5bae)**
- **원인** : 011-1 테스트가 회원가입 API 와 중복 아이디 거부를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.join(MemberJoinReqBody)` — `POST /api/v1/members`, 요청 본문 `username`·`password`·`nickname`(각 `@NotBlank`, 2\~30자)
  - 추가 : `MemberDto(id, createDate, modifyDate, name)`
- **설명**
  - 역할
    - `ApiV1MemberController.join` : 가입 요청 본문을 검사하고, 같은 아이디가 있으면 `ServiceException("409-1", ...)` 을 던진다. 409(Conflict)는 이미 있는 자원과 충돌한다는 뜻이다. 009-2 의 username 유니크 제약보다 먼저 막아 DB 오류 대신 정해진 형식으로 응답한다.
    - `MemberDto` : 가입 응답에 회원 id·날짜·이름만 담는다. 비밀번호·apiKey·username 은 넣지 않는다(8강).
  - 해결 : 로그인에 앞서 회원을 등록할 수 있어 011-1 테스트가 통과한다. 실행 확인 : 새 아이디 → `201` / "newbie님 환영합니다. 회원가입이 완료되었습니다.", `user1` 로 다시 가입 → `409` / `409-1`

    ```mermaid
    flowchart LR
      A["POST /api/v1/members"] --> B["findByUsername"]
      B -->|"이미 있음"| C["409, 409-1 이미 존재하는 아이디입니다."]
      B -->|"없음"| D["memberService.join"]
      D --> E["201, 201-1, MemberDto"]
    ```
  - 강사 저장소 : [018-2 커밋](https://github.com/jhs512/p-14181-2/commit/96b2c0db43cfe0265648725b8dc8faf273cd2652) `ApiV1MemberController.java`, `MemberDto.java`

### 012 아이디 중복 검사를 서비스로 이동

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bded92e75c4a7d7a2fe886604144d876726046bb)**
- **원인** : 아이디 중복 검사가 컨트롤러에 있어서, 컨트롤러를 거치지 않고 `MemberService.join` 을 부르는 곳(예: 샘플 데이터 `BaseInitData`)에서는 중복이 걸러지지 않는다.
- **작업**
  - 수정 : 아이디 중복 검사 위치
    - 이전 : `ApiV1MemberController.join`
    - 이후 : `MemberService.join`
- **설명**
  - 역할
    - `MemberService.join` : "같은 아이디로 두 번 가입할 수 없다"는 규칙을 지킨다. 어떤 경로로 가입하든 이 메서드를 거치므로 규칙이 빠지지 않는다.
    - `ApiV1MemberController.join` : 요청을 받아 서비스에 넘기고 응답을 만드는 일만 한다.
  - 해결 : 컨트롤러를 거치지 않는 `BaseInitData` 같은 곳에서도 중복 가입이 걸러진다. 서비스가 던진 `ServiceException("409-1", ...)` 은 008 의 처리기가 그대로 409 로 바꾸므로 동작이 같고, 테스트를 바꾸지 않고 011 테스트가 그대로 통과한다.

    ```mermaid
    flowchart LR
      subgraph 이전
        A1["ApiV1MemberController.join"] -->|"중복 검사"| S1["MemberService.join"]
        B1["BaseInitData"] -->|"검사 없음"| S1
      end
      subgraph 이후
        A2["ApiV1MemberController.join"] --> S2["MemberService.join, 중복 검사"]
        B2["BaseInitData"] --> S2
      end
    ```
  - 강사 저장소 : [019 커밋](https://github.com/jhs512/p-14181-2/commit/5fff00fcdba4c476b32fdfaeabe23d3bebdcf501) `MemberService.java`, `ApiV1MemberController.java`

### 013-1 로그인 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/85b6a32d48966ca46db3cd5c85cebec6d93498e7)**
- **원인** : 사용자가 apiKey 를 외우지 않아도 되게, username·password 로 로그인하면 apiKey 를 돌려주는 API 가 필요하다. 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t3` 로그인(`user1` / `1234`) — 200, `200-1`, "유저1님 환영합니다.", `data.item` 에 회원 정보, `data.apiKey` 에 그 회원의 apiKey
    - `t4` 틀린 비밀번호 — 401, `401-2`, "비밀번호가 일치하지 않습니다."
    - `t5` 존재하지 않는 아이디 — 401, `401-1`, "존재하지 않는 아이디입니다."
- **설명**
  - 역할
    - `ApiV1MemberControllerTest.t3` : `user1` / `1234` 로 로그인하면 200, `200-1`, "유저1님 환영합니다." 와 함께 `data.item` 에 회원 정보, `data.apiKey` 에 그 회원의 apiKey 가 오는지 확인한다. (참조 이름 `t2`)
    - `t4` : 틀린 비밀번호면 401, `401-2` 인지 확인한다.
    - `t5` : 없는 아이디면 401, `401-1` 인지 확인한다. `t4`, `t5` 는 참조에 없는 테스트로 참조 020-2 구현의 실패 응답을 확인한다.
  - 실패 이유 : `POST /api/v1/members/login` 을 처리할 메서드가 없어 세 테스트 모두 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [020 커밋](https://github.com/jhs512/p-14181-2/commit/23122d5519f8291d447c0e6ba256fc843cbd0366) `ApiV1MemberControllerTest.java` (결정 사항 10)

### 013-2 로그인으로 apiKey 발급

- **[링크](https://github.com/bin0421/NewSBB-6/commit/381a8caa188be5eaacb03e42cd5c747708723b8d)**
- **원인** : 013-1 테스트가 로그인 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.login(MemberLoginReqBody)` — `POST /api/v1/members/login`, 요청 본문 `username`·`password`
  - 추가 : 응답 본문 `MemberLoginResBody(item, apiKey)` — `item` 은 `MemberDto`
- **설명**
  - 역할
    - `ApiV1MemberController.login` : username 으로 회원을 찾고(없으면 `401-1`) 비밀번호를 비교한 뒤(틀리면 `401-2`) 그 회원의 apiKey 를 돌려준다. 회원 정보를 바꾸지 않으므로 `@Transactional(readOnly = true)` 이다.
    - `MemberLoginResBody(item, apiKey)` : 회원 정보(`MemberDto`)와 신분증인 apiKey 를 함께 담는다.
  - 해결 : 로그인은 "신분증 발급"이다(4강). 사용자는 username·password 로 로그인해 apiKey 를 받고, 이후 요청은 이 apiKey 로 인증하므로 username·password 는 로그인할 때 한 번만 네트워크로 보낸다. 013-1 테스트가 통과한다. 실행 확인 : `user2` / `1234` → `200` / "유저2님 환영합니다." / `data.apiKey` 에 36자 UUID, 틀린 비밀번호 → `401` / `401-2`. 21·22강(Postman 에서 apiKey 를 컬렉션 변수에 저장)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant M as ApiV1MemberController
      participant P as ApiV1PostController
      C->>M: POST /api/v1/members/login, username·password
      M-->>C: 200-1, item, apiKey
      Note over C: apiKey 를 저장
      C->>P: POST /api/v1/posts?apiKey=키
      P-->>C: 201, 작성자는 로그인한 회원
    ```
  - 강사 저장소 : [020-2 커밋](https://github.com/jhs512/p-14181-2/commit/f756bee171d759f103883cd4f93733bbc784a62a) `ApiV1MemberController.java`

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
  - 역할
    - 글 테스트 `t1`, `t11` : apiKey 를 `?apiKey=` 대신 헤더 `Authorization: Bearer <키>` 로 보내 작성·거부되는지 확인한다. `t1` 은 user2 를, `t11` 은 헤더로 보낸 무작위 UUID 를 쓴다.
    - 본문 오류 테스트 `t7`, `t8`, `t9` : user1 의 apiKey 를 헤더에 담아 인증은 통과시키고 본문 검사만 확인한다.
    - apiKey 파라미터 누락 테스트(`t10`)는 파라미터가 없어지므로 빠진다. 헤더가 빠진 경우는 015 에서 다시 확인한다.
    - `Bearer` 는 "소지자"라는 뜻으로, 이 토큰을 가진 사람이면 누구든 해당 권한을 쓸 수 있다는 의미다.
  - 실패 이유 : 컨트롤러가 아직 `apiKey` 파라미터를 요구하므로 `t1` 은 `Status expected:<201> but was:<400>`, `t11` 은 `Status expected:<401> but was:<400>` 로 실패한다.
  - 강사 저장소 : [023 커밋](https://github.com/jhs512/p-14181-2/commit/4cd404eb45186d3a6475c879c39898374ebb1dec) 일부 `ApiV1PostControllerTest.java` (결정 사항 6)

### 014-2 글 작성 인증을 Authorization 헤더로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9ec573fc9eacf0b9d97b5c0927e15b9fce83369a)**
- **원인** : 014-1 테스트가 apiKey 를 `Authorization: Bearer <키>` 헤더로 받으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write`
    - 이전 : `@NotBlank @Size(min = 30, max = 50) String apiKey` — 요청 파라미터
    - 이후 : `@NotBlank @Size(min = 30, max = 50) @RequestHeader("Authorization") String authorization` — 헤더 값에서 `"Bearer "` 를 떼어 apiKey 로 쓴다
- **설명**
  - 역할
    - `@RequestHeader("Authorization")` : 같은 이름의 요청 헤더 값(이름은 대소문자 구분 없음)을 매개변수로 넣는다. 컨트롤러는 그 값에서 `"Bearer "` 를 떼어 apiKey 로 쓴다.
    - 헤더 길이 검사(30\~50자) : `"Bearer "`(7자) + UUID(36자) = 43자를 기준으로 한다.
  - 해결 : apiKey 가 주소에 드러나지 않고 헤더로 오가 서버 로그·브라우저 기록에 남지 않으며, 014-1 테스트가 통과한다. 실행 확인 (로그인으로 받은 user2 의 apiKey) : `Authorization: Bearer <user2 키>` → `201` / `"authorName":"유저2"`, 없는 키 → `401` / `401-1`, 예전 방식 `?apiKey=`(헤더 없음) → `400` 이지만 스프링 기본 오류 본문이 나간다(`RsData` 아님, 015 에서 다룬다). 24강(Postman 의 Bearer Token 설정)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      A["Authorization: Bearer 키"] --> B["@RequestHeader 로 받기"]
      B --> C["길이 검사 30-50자"]
      C --> D["Bearer 접두어 떼기"]
      D --> E["findByApiKey"]
      E -->|"있음"| F["201 글 작성"]
      E -->|"없음"| G["401, 401-1"]
    ```
  - 강사 저장소 : [023 커밋](https://github.com/jhs512/p-14181-2/commit/4cd404eb45186d3a6475c879c39898374ebb1dec) `ApiV1PostController.java`

### 015-1 Authorization 헤더 누락 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cbfd2d44338054db4aa598c75e7ef5fdee2cf59c)**
- **원인** : `Authorization` 헤더 없이 요청하면 스프링이 `MissingRequestHeaderException` 을 기본 오류 본문(`timestamp`, `status`, `error`, `path`)으로 응답한다. 다른 검사 실패처럼 `RsData` 형식(`400-1`)으로 응답하게 테스트를 먼저 적는다.
- **작업**
  - 추가 : 글 작성 테스트 `t10`("글 작성, without Authorization header") — 400, `400-1`, 메시지가 `Authorization-NotBlank-` 로 시작
- **설명**
  - 역할
    - 글 테스트 `t10` : `Authorization` 헤더 없이 작성하면 400, `400-1` 이고 메시지가 `Authorization-NotBlank-` 로 시작하는지 확인한다. 메시지는 `헤더이름-NotBlank-설명` 형식이며, 설명 부분은 021(Rq 리팩터링)에서 바뀌므로 접두어만 검사한다.
  - 실패 이유 : 상태 코드는 400 이지만 본문이 스프링 기본 오류(`timestamp`, `status`, `error`, `path`)라 `No value at JSON path "$.resultCode"` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [025 커밋](https://github.com/jhs512/p-14181-2/commit/05c6b8e6470839e3b3e58b994be9b535f87e3bae) (결정 사항 11)

### 015-2 헤더 누락 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c41005058edea2a6f17696f739f6274508c29f51)**
- **원인** : 015-1 테스트가 헤더 누락을 `RsData` 형식 400 응답으로 바꾸라고 요구한다.
- **작업**
  - 추가 : `GlobalExceptionHandler.handle(MissingRequestHeaderException)` — 400, `400-1`, `헤더이름-NotBlank-예외 메시지`
- **설명**
  - 역할
    - `GlobalExceptionHandler.handle(MissingRequestHeaderException)` : 필수 헤더가 빠진 요청을 400 / `400-1` / `헤더이름-NotBlank-예외 메시지` 로 응답한다. 다른 검사 실패와 메시지 모양을 맞추려고 검사 이름 자리에 `NotBlank` 를 넣는다.
  - 해결 : `@RequestHeader` 는 기본이 `required = true` 라 헤더가 없으면 매개변수를 만드는 단계에서 `MissingRequestHeaderException` 이 난다. 값 검사(`@NotBlank` 등)보다 먼저라 `ConstraintViolationException` 처리기로는 잡히지 않았는데, 이 처리기가 생겨 헤더 누락도 `RsData` 형식으로 나가고 015-1 테스트가 통과한다. 실행 확인 : 헤더 없이 작성 → `400` / `"Authorization-NotBlank-Required request header 'Authorization' for method parameter type String is not present"`. 26강(Postman 의 인증 정보 상속)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      A["POST /api/v1/posts"] --> B["Authorization 헤더 있음?"]
      B -->|"없음"| C["MissingRequestHeaderException"]
      C --> D["새 처리기: 400, 400-1"]
      B -->|"있음"| E["@NotBlank·@Size 통과?"]
      E -->|"아니오"| F["ConstraintViolationException 처리기: 400, 400-1"]
      E -->|"예"| G["컨트롤러 write"]
    ```
  - 강사 저장소 : [025 커밋](https://github.com/jhs512/p-14181-2/commit/05c6b8e6470839e3b3e58b994be9b535f87e3bae) `GlobalExceptionHandler.java`

### 016-1 글 수정 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3c3d4593d41e5080c09268dd8630d3ff1096985b)**
- **원인** : 글 수정은 아무나 할 수 있다. 요청자가 누구인지 확인하고(인증), 그 사람이 이 글을 고칠 수 있는지 확인해야 한다(인가, 권한 체크). 작성자만 고칠 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 수정 테스트(`t2`) — 글 작성자(user1)의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : 글 수정 테스트 `t12`("글 수정, 작성자가 아닌 회원") — user2 의 apiKey 로 user1 의 글을 고치면 403, `403-1`, "글 수정 권한이 없습니다."
- **설명**
  - 역할
    - 글 테스트 `t2` : 작성자 user1 의 apiKey 를 `Authorization` 헤더에 담아 보내면 수정이 되는지 확인한다.
    - 글 테스트 `t12` : 작성자가 아닌 user2 가 user1 의 글을 고치려 하면 `403` / `403-1` "글 수정 권한이 없습니다." 로 막히는지 확인한다.
  - 실패 이유 : 수정 API 가 아직 요청자를 확인하지 않아 남의 글도 고쳐진다. `t12` 가 `Status expected:<403> but was:<200>` 으로 실패한다. 401(Unauthorized)은 누구인지 모르는 인증 실패, 403(Forbidden)은 누구인지는 알지만 권한이 없는 인가 실패다.
  - 강사 저장소 : [027 커밋](https://github.com/jhs512/p-14181-2/commit/0756257264b3a78253538cea8a1053ba06e2e3fb) 일부 `ApiV1PostControllerTest.java` (결정 사항 10)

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
  - 역할
    - `ApiV1PostController.modify` : `Authorization` 헤더의 apiKey 로 요청자를 찾고(인증), 글을 찾은 뒤 작성자와 비교해(인가) 다르면 `403-1` 로 막는다.
    - `BaseEntity.equals`, `hashCode` : 클래스가 같은지 대신 `BaseEntity` 인지를 보고, 필드 대신 `getId()` 로 비교한다. 그래서 Hibernate 지연 로딩 프록시(`Member` 를 상속한 다른 클래스, `id` 필드는 비어 있음)와 실제 엔티티를 같은 회원으로 본다.
  - 해결 : 작성자만 글을 고칠 수 있다. 작성자 확인은 `actor.equals(post.getAuthor())` 인데 `post.getAuthor()` 는 `LAZY` 라 프록시일 수 있어서, 컨트롤러만 먼저 바꿨을 때는 작성자 본인의 수정(`t2`)도 `Status expected:<200> but was:<403>` 으로 실패했다. `equals` 를 고친 뒤 016-1 테스트가 통과한다. 실행 확인 : user1 의 키로 1번 글 수정 → `200`, user2 의 키 → `403` / `403-1`.

    ```mermaid
    flowchart LR
      A["actor (실제 Member, id 1)"] --> C{"equals 비교"}
      B["post.getAuthor() (프록시, id 필드 비어 있음)"] --> C
      C -->|"이전 : 클래스가 다름"| D["false, 작성자도 403"]
      C -->|"이후 : getId() 가 둘 다 1"| E["true, 수정 허용"]
    ```
  - 강사 저장소 : [027 커밋](https://github.com/jhs512/p-14181-2/commit/0756257264b3a78253538cea8a1053ba06e2e3fb) `ApiV1PostController.java`, `BaseEntity.java`

### 017-1 글 삭제 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d7a1ee88dc6e63b997cbcb2ece896a62490fba67)**
- **원인** : 글 삭제도 아무나 할 수 있다. 작성자만 삭제할 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 글 삭제 테스트(`t3`) — 글 작성자의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : 글 삭제 테스트 `t13`("글 삭제, 작성자가 아닌 회원") — user2 의 apiKey 로 user1 의 글을 지우면 403, `403-1`, "글 삭제 권한이 없습니다."
- **설명**
  - 역할
    - 글 테스트 `t3` : 작성자의 apiKey 를 `Authorization` 헤더에 담아 보내면 삭제가 되는지 확인한다.
    - 글 테스트 `t13` : user2 가 user1 의 글을 지우려 하면 `403` / `403-1` "글 삭제 권한이 없습니다." 로 막히는지 확인한다. 참조 028 의 구현은 삭제를 막을 때도 수정 메시지를 복사한 "글 수정 권한이 없습니다." 로 응답하지만, 이 저장소는 삭제 메시지로 정했다.
  - 실패 이유 : 삭제 API 가 아직 요청자를 확인하지 않아 남의 글도 지워진다. `t13` 이 `Status expected:<403> but was:<200>` 으로 실패한다.
  - 강사 저장소 : [028 커밋](https://github.com/jhs512/p-14181-2/commit/33ecb10e3b198b1ac6d41167187fcc25226e3c23) 일부 `ApiV1PostControllerTest.java` (결정 사항 10, 11)

### 017-2 글 삭제 인증과 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e5589377b54ca0881274502a47f930d53bb50435)**
- **원인** : 017-1 테스트가 글 삭제 때 요청자를 확인하고, 작성자가 아니면 403 으로 막으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.delete`
    - 이전 : `delete(id)`
    - 이후 : `delete(id, @RequestHeader("Authorization") String authorization)` — apiKey 로 요청자를 찾고, 글 작성자와 다르면 `ServiceException("403-1", "글 삭제 권한이 없습니다.")`
- **설명**
  - 역할
    - `ApiV1PostController.delete` : 수정(016-2)과 같은 순서로 헤더 apiKey 로 요청자를 찾고, 글을 찾은 뒤 작성자와 다르면 `403-1` "글 삭제 권한이 없습니다." 로 막는다.
  - 해결 : 작성자만 글을 지울 수 있고, 017-1 테스트가 통과한다. 실행 확인 : user2 의 키로 1번 글 삭제 → `403` / "글 삭제 권한이 없습니다.", user1 의 키 → `200`. 대신 글 작성·수정·삭제 세 곳에 같은 인증 코드가 반복된다.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant P as ApiV1PostController
      participant M as MemberService
      C->>P: DELETE /api/v1/posts/1, Authorization Bearer apiKey
      P->>M: findByApiKey
      M-->>P: actor
      P->>P: 글 조회, 작성자와 actor 비교
      alt 작성자
        P-->>C: 200 삭제
      else 작성자 아님
        P-->>C: 403-1 글 삭제 권한이 없습니다
      end
    ```
  - 강사 저장소 : [028 커밋](https://github.com/jhs512/p-14181-2/commit/33ecb10e3b198b1ac6d41167187fcc25226e3c23) `ApiV1PostController.java` (결정 사항 11)

### 018-1 댓글 작성 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/02a0bc62d8a0964ee4e476430226ddff706be619)**
- **원인** : 댓글 작성자는 아직 5강의 임시 코드대로 `user1` 로 고정돼 있다. 글처럼 `Authorization` 헤더의 apiKey 로 작성자를 정하게 테스트를 먼저 적는다.
- **작업**
  - 수정 : 댓글 작성 테스트(`t5`)
    - 이전 : 헤더 없음, 작성자 `user1` 기대
    - 이후 : user2 의 apiKey 를 `Authorization: Bearer` 헤더로 보내고, 작성자 `user2` 기대
- **설명**
  - 역할
    - 댓글 테스트 `t5` : user2 의 apiKey 를 `Authorization: Bearer` 헤더로 보내면 댓글 작성자가 user2 가 되는지 확인한다. 참조 테스트는 user1 의 키를 쓰지만, 고정 작성자와 같으면 구현 전에도 통과하므로 user2 로 했다.
  - 실패 이유 : 컨트롤러가 헤더를 보지 않고 작성자를 5강의 임시 코드대로 user1 로 고정해서 `expected: "user2" but was: "user1"` 로 실패한다.
  - 강사 저장소 : [029 커밋](https://github.com/jhs512/p-14181-2/commit/82d883138bbb9e83fb54cab2ade53c1c2dcea667) 일부 `ApiV1PostCommentControllerTest.java` (결정 사항 10)

### 018-2 댓글 작성자를 Authorization 헤더로 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/5700dda9267c066f00b963d5ccb390d5144307a8)**
- **원인** : 018-1 테스트가 댓글 작성자를 `Authorization` 헤더의 apiKey 로 정하라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostCommentController.write`
    - 이전 : `write(postId, reqBody)` — 작성자 `user1` 고정
    - 이후 : `write(postId, reqBody, @RequestHeader("Authorization") String authorization)` — apiKey 로 요청자를 찾아 작성자로 지정, 없으면 `401-1`
- **설명**
  - 역할
    - `ApiV1PostCommentController.write` : `Authorization` 헤더의 apiKey 로 요청자를 찾아 댓글 작성자로 정한다. 없는 키면 `401-1`. 5강의 임시 코드(`findByUsername("user1")`)는 이제 모두 사라졌다.
  - 해결 : 댓글도 글처럼 요청한 사람이 작성자가 되고 018-1 테스트가 통과한다. 댓글 컨트롤러에는 `@Validated` 가 없어 헤더 매개변수의 `@NotBlank`, `@Size` 는 실제로 돌지 않고(참조와 같음), 헤더가 아예 없으면 015 의 처리기가 400 으로 응답한다. 실행 확인 : user2 의 키로 댓글 작성 → `201` / `"authorName":"유저2"`, 헤더 없이 → `400` / `Authorization-NotBlank-...`.
  - 강사 저장소 : [029 커밋](https://github.com/jhs512/p-14181-2/commit/82d883138bbb9e83fb54cab2ade53c1c2dcea667) `ApiV1PostCommentController.java`

### 019-1 댓글 수정·삭제 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cde74b50fdd42bf305ebe2b10ce2fe19e451fe57)**
- **원인** : 댓글 수정·삭제도 아무나 할 수 있다. 댓글 작성자만 고치고 지울 수 있다는 규칙을 먼저 테스트로 적는다.
- **작업**
  - 수정 : 댓글 삭제·수정 테스트(`t3`, `t4`) — 댓글 작성자의 apiKey 를 `Authorization` 헤더에 담아 보낸다
  - 추가 : `t6`("댓글 삭제, 작성자가 아닌 회원") — 403, `403-1`, "댓글 삭제 권한이 없습니다."
  - 추가 : `t7`("댓글 수정, 작성자가 아닌 회원") — 403, `403-1`, "댓글 수정 권한이 없습니다."
- **설명**
  - 역할
    - 댓글 테스트 `t3`, `t4` : 댓글 작성자의 apiKey 를 헤더에 담아 보내면 삭제·수정이 되는지 확인한다.
    - 댓글 테스트 `t6` : user2 가 user1 의 1번 댓글을 지우려 하면 `403` / `403-1` "댓글 삭제 권한이 없습니다." 인지 확인한다.
    - 댓글 테스트 `t7` : user2 가 1번 댓글을 고치려 하면 `403` / `403-1` "댓글 수정 권한이 없습니다." 인지 확인한다.
  - 실패 이유 : 댓글 수정·삭제 API 가 아직 요청자를 확인하지 않아 `t6`, `t7` 이 `Status expected:<403> but was:<200>` 으로 실패한다.
  - 강사 저장소 : [030 커밋](https://github.com/jhs512/p-14181-2/commit/37b95abd61162dabdfa84d5ee06d4617c3cde64e) 일부 `ApiV1PostCommentControllerTest.java` (결정 사항 10)

### 019-2 댓글 수정·삭제 인증과 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c131a4a84123c443434ff408fabfc44bb798b2e7)**
- **원인** : 019-1 테스트가 댓글 수정·삭제 때 요청자를 확인하고, 댓글 작성자가 아니면 403 으로 막으라고 요구한다.
- **작업**
  - 수정 : `ApiV1PostCommentController.delete`, `modify` — `@RequestHeader("Authorization") String authorization` 을 받아 apiKey 로 요청자를 찾고, 댓글 작성자와 다르면 `ServiceException("403-1", "댓글 삭제 권한이 없습니다." / "댓글 수정 권한이 없습니다.")`
- **설명**
  - 역할
    - `ApiV1PostCommentController.delete`, `modify` : 헤더 apiKey 로 요청자를 찾고, 글 작성자가 아니라 댓글 작성자(`postComment.getAuthor()`)와 비교해 다르면 `403-1` 로 막는다. 016-2 에서 고친 `equals` 덕분에 지연 로딩 프록시와도 맞게 비교된다.
  - 해결 : 댓글 작성자만 댓글을 고치고 지울 수 있고, 019-1 테스트가 통과한다. 실행 확인 : 1번 댓글(작성자 user1)을 user2 의 키로 수정·삭제 → `403`, user1 의 키 → `200`. 이제 글·댓글 작성·수정·삭제 여섯 곳에 "헤더에서 apiKey 꺼내기 → 회원 찾기 → 없으면 401" 코드가 똑같이 반복되고, 020·021 에서 한곳으로 모은다.
  - 강사 저장소 : [030 커밋](https://github.com/jhs512/p-14181-2/commit/37b95abd61162dabdfa84d5ee06d4617c3cde64e) `ApiV1PostCommentController.java`

### 020 요청 스코프 Rq 빈 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/72e8c9a2f7984b14e85d2fb8b7d54f14b77ba40c)**
- **원인** : 여섯 개 컨트롤러 메서드가 "헤더에서 apiKey 꺼내기 → 회원 찾기" 코드를 똑같이 반복한다. 컨트롤러들이 함께 쓰는 요청 관련 기능을 모아 둘 곳이 필요하다.
- **작업**
  - 추가 : `Rq`(`com.back.global.rq`) — `@Component` + `@RequestScope`, 아직 `null` 을 돌려주는 `getActor()` 하나만 둔다
- **설명**
  - 역할
    - `Rq`(`@Component` + `@RequestScope`) : 컨트롤러들이 함께 쓸 요청 관련 기능을 모아 둘 곳. HTTP 요청마다 새로 만들어지고 요청이 끝나면 사라지므로 "이번 요청을 보낸 사람" 같은 요청별 상태를 다루기에 맞다. 아직 `getActor()` 는 `null` 을 돌려준다.
  - 해결 : 반복되는 인증 코드를 옮길 자리가 생겼다. 싱글톤인 컨트롤러에는 실제 `Rq` 대신 프록시가 주입되고, 프록시는 호출될 때마다 지금 요청의 `Rq` 를 찾아 넘긴다(한 요청 안에서는 같은 `Rq`, 32강). 확인 (커밋하지 않은 031 의 출력 코드로 실행) : 글 목록을 세 번 요청하니 `memberService` 는 세 번 모두 같은 객체(`MemberService@4f50e974`), `rq` 는 요청마다 다른 객체(`Rq@688943a9`, `Rq@1e0b6554`, `Rq@37c8f1ed`)였다. 아직 `Rq` 를 쓰는 곳이 없어 동작은 그대로이고 모든 테스트가 통과한다.

    ```mermaid
    flowchart LR
      C["ApiV1PostController (싱글톤)"] --> P["Rq 프록시"]
      P -->|"요청 1"| R1["Rq@688943a9"]
      P -->|"요청 2"| R2["Rq@1e0b6554"]
      P -->|"요청 3"| R3["Rq@37c8f1ed"]
      C --> M["MemberService@4f50e974 (항상 같음)"]
    ```
  - 강사 저장소 : [031 커밋](https://github.com/jhs512/p-14181-2/commit/827ea39649cddb77976ef0ee2829d71862e732a1), [032 커밋](https://github.com/jhs512/p-14181-2/commit/f1eca0995d422de768013e121a83772fe1dac9e2) `Rq.java` (결정 사항 11)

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
  - 역할
    - `Rq.getActor()` : 지금 요청의 `Authorization` 헤더를 읽어 `"Bearer "` 를 떼고 `MemberService.findByApiKey` 로 요청자를 찾는다. 요청 스코프 빈이라 필드의 `HttpServletRequest` 는 언제나 지금 처리 중인 요청이다.
    - 글·댓글 컨트롤러의 여섯 메서드 : `@RequestHeader` 매개변수와 회원 조회 코드 없이 `rq.getActor()` 한 줄로 "지금 요청한 사람"을 얻는다. 의존성도 `MemberService` 에서 `Rq` 로 바뀌었다.
  - 해결 : 인증 코드가 `Rq` 한곳에 모였다. 오류 응답은 바꾸지 않는 순수 리팩터링이라 테스트를 바꾸지 않았고 모두 통과한다. 없는 키는 그대로 401 / `401-1` "존재하지 않는 apiKey 입니다.", 헤더 없음은 400 / `400-1` / `Authorization-NotBlank-` 형식을 유지하고, `Rq` 가 직접 판단하므로 뒤 문구만 "Authorization 헤더가 존재하지 않습니다." 이다(참조 033 은 이때 `401-1`·`401-2`·`401-3` 으로 바꾼다). 매개변수와 함께 `@Size(min = 30, max = 50)` 길이 검사가 사라져 길이가 틀린 키도 회원 조회에서 `401-1` 이 되고, 015 의 `MissingRequestHeaderException` 처리기는 쓰이지 않게 됐다(참조와 같이 남겨 둠). 실행 확인 : user2 의 키로 글 작성 → `201`, 헤더 없음 → `400`, 없는 키 → `401` / `401-1`, 남의 글 수정 → `403`, 자기 댓글 삭제 → `200`. 34강(Rq 는 컨트롤러 수준의 중복 코드를 모으는 역할)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      subgraph 이전
        A1["글·댓글 메서드 6개"] -->|"각자 헤더 받기"| B1["memberService.findByApiKey"]
      end
      subgraph 이후
        A2["글·댓글 메서드 6개"] -->|"rq.getActor()"| R["Rq"]
        R -->|"헤더 읽기, Bearer 떼기"| B2["memberService.findByApiKey"]
      end
    ```
  - 강사 저장소 : [033 커밋](https://github.com/jhs512/p-14181-2/commit/d271faa5f203294a17b81b13872422bf891e9b69) `Rq.java`, `ApiV1PostController.java`, `ApiV1PostCommentController.java` (결정 사항 11)

### 022 Rq 의 요청 스코프 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3330ad385195aed70f94562e0bdb4cb8f44d61ee)**
- **원인** : `Rq` 는 요청마다 새로 만들어진다(`@RequestScope`). 그런데 `Rq` 는 요청 정보를 필드에 저장하지 않고 `HttpServletRequest` 를 읽기만 하므로, 요청마다 새 객체를 만들 필요가 없다(35강).
- **작업**
  - 삭제 : `Rq` 의 `@RequestScope`
- **설명**
  - 역할
    - `Rq` : `@RequestScope` 가 빠져 애플리케이션에 하나뿐인 싱글톤이 됐다. 요청 정보를 필드에 저장하지 않고 `HttpServletRequest` 를 읽기만 하므로 요청마다 새로 만들 필요가 없다(35강). 필드의 `HttpServletRequest` 는 스프링이 넣어 준 프록시라서, 호출되는 순간 지금 처리 중인 요청 객체로 연결된다. (강의 비유 : 직원 `Rq` 는 한 명이지만, 지금 응대 중인 손님에 맞춰 바뀌는 "마법의 카드키"를 들고 있다)
  - 해결 : 요청마다 `Rq` 를 만드는 비용 없이 같은 동작을 한다. 동작이 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않고 모두 통과한다. 실행 확인 : user2 의 키로 1번 글 수정 → `403`, 바로 다음 요청에서 user1 의 키로 댓글 삭제 → `200`. 다만 요청별 값(예: 찾은 회원)을 `Rq` 필드에 저장하기 시작하면 요청끼리 섞이므로 그때는 다시 `@RequestScope` 가 필요하다.

    ```mermaid
    flowchart LR
      R["Rq (싱글톤 하나)"] --> P["HttpServletRequest 프록시"]
      P -->|"요청 1 처리 중"| Q1["요청 1 (user2 키)"]
      P -->|"요청 2 처리 중"| Q2["요청 2 (user1 키)"]
    ```
  - 강사 저장소 : [035 커밋](https://github.com/jhs512/p-14181-2/commit/aac67bce80b14777cfa3f55a5906af3571f8523e) `Rq.java`

### 023-1 삭제 권한 응답 코드 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b1ea99fead53d6fc114393a8648e5adbe712f453)**
- **원인** : 수정 권한 없음과 삭제 권한 없음이 같은 `403-1` 이라 `resultCode` 만으로는 어떤 권한이 없는지 구분할 수 없다. 36강에서 권한 체크를 엔티티로 옮기면서 삭제를 `403-2` 로 나누므로, 바뀐 응답을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 글 삭제 권한 테스트(`t13`), 댓글 삭제 권한 테스트(`t6`)
    - 이전 : `403-1`
    - 이후 : `403-2`
- **설명**
  - 역할
    - 글 테스트 `t13`, 댓글 테스트 `t6` : 남의 글·댓글을 지우려 하면 `resultCode` 가 수정 권한 없음(`403-1`)과 구별되는 `403-2` 인지 확인한다. 삭제 권한 테스트는 참조에서 38·39강에 나오지만, 이 저장소는 017·019 에서 이미 넣었으므로 기대값만 바꾼다.
  - 실패 이유 : 아직 삭제도 `403-1` 로 응답하므로 두 테스트가 `JSON path "$.resultCode" expected:<403-2> but was:<403-1>` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [036 커밋](https://github.com/jhs512/p-14181-2/commit/c51448300390d6b0e84086bb70fa808855f59d80) (결정 사항 12, 13)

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
  - 역할
    - `Post.checkActorCanModify`, `checkActorCanDelete` : 요청자가 글 작성자가 아니면 각각 `403-1` "글 수정 권한이 없습니다.", `403-2` "글 삭제 권한이 없습니다." 를 던진다. 판단에 필요한 정보(작성자)를 글 자신이 가지고 있으므로 "누가 고칠 수 있는가"라는 비즈니스 규칙을 엔티티가 맡는다. 비즈니스 로직을 담을 수 있는 곳은 서비스와 엔티티다(36강).
    - `PostComment.checkActorCanModify`, `checkActorCanDelete` : 댓글에 대해 같은 일을 한다(`403-1`, `403-2`).
    - 글·댓글 수정·삭제 컨트롤러 : 직접 비교하던 `if` 대신 엔티티 메서드를 부르기만 한다.
  - 해결 : 컨트롤러 네 곳에 흩어진 권한 규칙이 엔티티로 모였고, 삭제 권한 없음이 `403-2` 로 나뉘어 023-1 테스트가 통과한다. 인증(너 누구야?)은 `Rq` 가, 인가(너 이거 할 수 있어?)는 엔티티가 맡는다. 실행 확인 : user2 가 1번 글 삭제 → `403-2`, 1번 댓글 삭제 → `403-2`, 1번 댓글 수정 → `403-1`.

    ```mermaid
    flowchart LR
      C["컨트롤러"] -->|"rq.getActor()"| R["Rq : 인증"]
      C -->|"post.checkActorCanDelete(actor)"| E["Post, PostComment : 인가"]
      E -->|"수정 권한 없음"| X1["403-1"]
      E -->|"삭제 권한 없음"| X2["403-2"]
    ```
  - 강사 저장소 : [036 커밋](https://github.com/jhs512/p-14181-2/commit/c51448300390d6b0e84086bb70fa808855f59d80) `Post.java`, `PostComment.java`, `ApiV1PostController.java` (결정 사항 11)

### 024-1 인증 정보 없음 응답 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/81b239e42aa63e5c5ef502c25d4d4d54822025b2)**
- **원인** : 인증 정보 없이 글을 쓰면 400(잘못된 요청) `Authorization-NotBlank-...` 로 응답한다. 하지만 이것은 요청 형식이 틀린 것이 아니라 "누구인지 모르는" 상황이므로 401 이 맞고, 사용자에게는 "로그인 후 이용해주세요." 가 더 알맞은 안내다(37강).
- **작업**
  - 수정 : 헤더 없는 글 작성 테스트(`t10`)
    - 이전 : 400, `400-1`, 메시지가 `Authorization-NotBlank-` 로 시작
    - 이후 : 401, `401-1`, "로그인 후 이용해주세요."
- **설명**
  - 역할
    - 글 테스트 `t10` : 인증 정보 없이 글을 쓰면 400 이 아니라 `401` / `401-1` "로그인 후 이용해주세요." 인지 확인한다. 요청 형식이 틀린 것이 아니라 누구인지 모르는 상황이기 때문이다(37강).
  - 실패 이유 : `Rq` 가 아직 400 으로 응답하므로 `Status expected:<401> but was:<400>` 으로 실패한다. 권한·인증 체크는 개발자가 직접 짜는 코드라 실수하기 쉬워서, 어노테이션으로 처리되는 값 검사보다 테스트를 꼼꼼히 만드는 것이 좋다(37강).
  - 강사 저장소 : [037 커밋](https://github.com/jhs512/p-14181-2/commit/adcf51450b9d8be08c1eab173c5f068885248b1d) 일부 `ApiV1PostControllerTest.java` (결정 사항 13)

### 024-2 인증 정보 없음 응답을 401 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b1dfd8b83ebbd5e602f2bbb0d076a22401ba9866)**
- **원인** : 024-1 테스트가 인증 정보가 없으면 401 / `401-1` "로그인 후 이용해주세요." 로 응답하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()` 의 헤더 없음 응답
    - 이전 : `ServiceException("400-1", "Authorization-NotBlank-Authorization 헤더가 존재하지 않습니다.")`
    - 이후 : `ServiceException("401-1", "로그인 후 이용해주세요.")`
- **설명**
  - 역할
    - `Rq.getActor()` : 헤더가 없으면 `401-1` "로그인 후 이용해주세요." 를 던진다.
  - 해결 : `Rq` 를 쓰는 모든 API(글·댓글 작성·수정·삭제)가 한 줄 변경으로 같은 응답을 받고, 024-1 테스트가 통과한다. 실행 확인 : 헤더 없이 글 작성·댓글 삭제 → 둘 다 `401` / "로그인 후 이용해주세요.". 아직 없는 apiKey 도 `401-1`("존재하지 않는 apiKey 입니다.")이라 두 경우의 코드가 같고, 025 에서 `401-3` 으로 나눈다.
  - 강사 저장소 : [037 커밋](https://github.com/jhs512/p-14181-2/commit/adcf51450b9d8be08c1eab173c5f068885248b1d) `Rq.java`

### 025-1 잘못된 인증 헤더 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/682d3ce9f81b7c280d03529e1a0856e3e38ae9a2)**
- **원인** : 인증 실패 이유가 응답에 잘 드러나지 않는다. 없는 apiKey 도 인증 정보 없음과 같은 `401-1` 이고, `Bearer ` 없이 키만 보내도 통과한다. 실패 이유마다 다른 코드로 응답하도록 테스트를 먼저 적는다.
- **작업**
  - 수정 : 없는 apiKey 테스트(`t11`)
    - 이전 : `401-1` "존재하지 않는 apiKey 입니다."
    - 이후 : `401-3` "API 키가 유효하지 않습니다."
  - 추가 : `t14`("글 작성, with not Bearer authorization header") — `Authorization` 헤더에 `Bearer ` 없이 키만 보내면 401, `401-2`, "Authorization 헤더가 Bearer 형식이 아닙니다."
- **설명**
  - 역할
    - 글 테스트 `t11` : 없는 apiKey 로 요청하면 `401-3` "API 키가 유효하지 않습니다." 인지 확인한다.
    - 글 테스트 `t14` : `Authorization` 헤더에 `Bearer ` 없이 키만 보내면 `401` / `401-2` "Authorization 헤더가 Bearer 형식이 아닙니다." 인지 확인한다. 참조에 없는 테스트로, 참조 033 `Rq` 의 `401-2` 검사를 확인한다.
  - 실패 이유 : `t11` 은 `JSON path "$.resultCode" expected:<401-3> but was:<401-1>`. `t14` 는 `Rq` 가 `"Bearer "` 를 `replace` 로 지우기만 해서 접두어가 없어도 키가 그대로 쓰여 `Status expected:<401> but was:<201>` 로 글이 작성돼 버린다. 정리하면 인증 정보 없음 `401-1`, 형식 틀림 `401-2`, 키 틀림 `401-3` 이다.
  - 강사 저장소 : [038 커밋](https://github.com/jhs512/p-14181-2/commit/3de3587458d7b5344c03caa7c7bccd346c646fea) `ApiV1PostControllerTest.java` (결정 사항 13)

### 025-2 Bearer 형식 검사와 없는 apiKey 응답 변경

- **[링크](https://github.com/bin0421/NewSBB-6/commit/76c65adcbf9c548c4470b0885cde094a56d1b3de)**
- **원인** : 025-1 테스트가 `Bearer` 형식이 아니면 `401-2`, 없는 apiKey 면 `401-3` 으로 응답하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : `replace("Bearer ", "")` 로 접두어를 지우고, 없는 키는 `401-1` "존재하지 않는 apiKey 입니다."
    - 이후 : `startsWith("Bearer ")` 가 아니면 `401-2`, 접두어 뒤를 `substring(...).trim()` 으로 잘라 apiKey 로 쓰고, 없는 키는 `401-3` "API 키가 유효하지 않습니다."
- **설명**
  - 역할
    - `Rq.getActor()` : 헤더 맨 앞이 `"Bearer "` 인지 먼저 확인해 아니면 `401-2` 를 던지고, 접두어 뒤를 `substring(...).trim()` 으로 잘라 apiKey 로 쓴다. 그 키의 회원이 없으면 `401-3` "API 키가 유효하지 않습니다.". 이전의 `replace` 는 문자열 어디에 있든 `"Bearer "` 를 지우고 없으면 그대로 둬서 키만 보내도 통과했다.
  - 해결 : 인증 실패 이유마다 응답 코드가 달라져 025-1 테스트가 통과한다. 이 단계의 `Rq` 는 강사 저장소 037 커밋 시점의 `Rq` 와 같다. 실행 확인 : 접두어 없이 키만 → `401-2`, `Bearer wrong-api-key` → `401-3`, `Bearer <user2 키>` → `201`.

    ```mermaid
    flowchart TD
      A["Authorization 헤더"] --> B{"비어 있나"}
      B -->|"예"| E1["401-1 로그인 후 이용해주세요"]
      B -->|"아니오"| C{"Bearer 로 시작하나"}
      C -->|"아니오"| E2["401-2 Bearer 형식이 아닙니다"]
      C -->|"예"| D{"apiKey 회원 있나"}
      D -->|"아니오"| E3["401-3 API 키가 유효하지 않습니다"]
      D -->|"예"| OK["actor 반환"]
    ```
  - 강사 저장소 : [033 커밋](https://github.com/jhs512/p-14181-2/commit/d271faa5f203294a17b81b13872422bf891e9b69) 일부 `Rq.java` (결정 사항 13)

### 025-3 글 권한 메시지 번호 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dd244affd27081eca0e72104cfde9fafd7f64a36)**
- **원인** : 권한이 없다는 응답만으로는 어느 글에 대한 권한이 없는지 알 수 없다. 메시지에 글 번호를 넣도록 테스트를 먼저 바꾼다.
- **작업**
  - 수정 : 글 수정·삭제 권한 테스트(`t12`, `t13`)
    - 이전 : "글 수정 권한이 없습니다.", "글 삭제 권한이 없습니다."
    - 이후 : "1번 글 수정 권한이 없습니다.", "1번 글 삭제 권한이 없습니다." (`"%d번 ...".formatted(id)`)
- **설명**
  - 역할
    - 글 테스트 `t12`, `t13` : 권한 없음 메시지에 어느 글인지 번호가 들어가는지("1번 글 수정 권한이 없습니다.", "1번 글 삭제 권한이 없습니다.") 확인한다. 참조는 이 테스트를 새로 넣고 user3 을 쓰지만, 이 저장소는 016·017 의 테스트(user2)의 기대값만 바꾼다.
  - 실패 이유 : 아직 번호 없는 메시지라 `JSON path "$.msg" expected:<1번 글 수정 권한이 없습니다.> but was:<글 수정 권한이 없습니다.>` 로 두 테스트가 실패한다.
  - 강사 저장소 : [038-2 커밋](https://github.com/jhs512/p-14181-2/commit/62109d9c3ec114ae4593567ff6667d8c835b156d), [038-3 커밋](https://github.com/jhs512/p-14181-2/commit/f354adb9915f65ddf5b734e9f937b4e691e9e632) `ApiV1PostControllerTest.java` (결정 사항 12)

### 025-4 글 권한 메시지에 글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cf7861add70c0e96db250c1cd43c766e26e8e4e1)**
- **원인** : 025-3 테스트가 글 권한 메시지에 글 번호를 요구한다.
- **작업**
  - 수정 : `Post.checkActorCanModify`, `checkActorCanDelete` 의 메시지
    - 이전 : "글 수정 권한이 없습니다.", "글 삭제 권한이 없습니다."
    - 이후 : "%d번 글 수정 권한이 없습니다.", "%d번 글 삭제 권한이 없습니다." (`getId()`)
- **설명**
  - 역할
    - `Post.checkActorCanModify`, `checkActorCanDelete` : 권한 없음 메시지에 자기 번호(`getId()`)를 넣어 "1번 글 수정 권한이 없습니다." 처럼 응답한다. 권한 체크가 엔티티에 있으므로(023-2) 번호를 바로 쓸 수 있다.
  - 해결 : 응답만 보고 어느 글에 대한 권한이 없는지 알 수 있고, 025-3 테스트가 통과한다. 실행 확인 : user2 가 1번 글 삭제 → `403-2` / "1번 글 삭제 권한이 없습니다.", 댓글은 아직 번호 없음(026-2 에서 바꾼다).
  - 강사 저장소 : [038-2 커밋](https://github.com/jhs512/p-14181-2/commit/62109d9c3ec114ae4593567ff6667d8c835b156d) 일부 `Post.java` (결정 사항 13)

### 026-1 댓글 권한 메시지 번호 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3ee17823246d2a3b67911bb32ed159ca1600ca02)**
- **원인** : 글처럼 댓글 권한 메시지에도 어느 댓글인지 번호를 넣도록 테스트를 먼저 바꾼다.
- **작업**
  - 수정 : 댓글 삭제·수정 권한 테스트(`t6`, `t7`)
    - 이전 : "댓글 삭제 권한이 없습니다.", "댓글 수정 권한이 없습니다."
    - 이후 : "1번 댓글 삭제 권한이 없습니다.", "1번 댓글 수정 권한이 없습니다."
- **설명**
  - 역할
    - 댓글 테스트 `t6`, `t7` : 권한 없음 메시지에 댓글 번호가 들어가는지("1번 댓글 삭제 권한이 없습니다.", "1번 댓글 수정 권한이 없습니다.") 확인한다. 참조는 테스트를 새로 넣지만, 이 저장소는 019 의 테스트 기대값만 바꾼다.
  - 실패 이유 : 아직 번호 없는 메시지라 `JSON path "$.msg" expected:<1번 댓글 삭제 권한이 없습니다.> but was:<댓글 삭제 권한이 없습니다.>` 로 두 테스트가 실패한다.
  - 강사 저장소 : [039 커밋](https://github.com/jhs512/p-14181-2/commit/af8f340f6ed2a93afdba543f6262463c043f47b6), [039-2 커밋](https://github.com/jhs512/p-14181-2/commit/89fb5030bc9d0be4ccfc24bcac25f81a2d7f864d) `ApiV1PostCommentControllerTest.java` (결정 사항 12)

### 026-2 댓글 권한 메시지에 댓글 번호 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6c80151859cd75916a52a7c6cd40700f540ce56f)**
- **원인** : 026-1 테스트가 댓글 권한 메시지에 댓글 번호를 요구한다.
- **작업**
  - 수정 : `PostComment.checkActorCanModify`, `checkActorCanDelete` 의 메시지
    - 이전 : "댓글 수정 권한이 없습니다.", "댓글 삭제 권한이 없습니다."
    - 이후 : "%d번 댓글 수정 권한이 없습니다.", "%d번 댓글 삭제 권한이 없습니다." (`getId()`)
- **설명**
  - 역할
    - `PostComment.checkActorCanModify`, `checkActorCanDelete` : 권한 없음 메시지에 자기 번호(`getId()`)를 넣어 "1번 댓글 수정 권한이 없습니다." 처럼 응답한다.
  - 해결 : 026-1 테스트가 통과하고, 글·댓글의 권한 응답이 강사 저장소 039-2 시점과 같아졌다 : 수정 `403-1`, 삭제 `403-2`, 메시지에 번호. 실행 확인 : user2 가 1번 댓글 삭제 → `403-2` / "1번 댓글 삭제 권한이 없습니다.", 수정 → `403-1` / "1번 댓글 수정 권한이 없습니다.".
  - 강사 저장소 : [038-2 커밋](https://github.com/jhs512/p-14181-2/commit/62109d9c3ec114ae4593567ff6667d8c835b156d) 일부 `PostComment.java` (결정 사항 13)

### 027-1 내 정보 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ad9b66ec6210016820f49554e343b20c782856ab)**
- **원인** : 클라이언트가 지금 로그인한 사람이 누구인지(이름 등) 알아낼 방법이 없다. 인증 정보로 자기 정보를 돌려주는 "내 정보" API 를 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t6` 내 정보 — user1 의 apiKey 로 `GET /api/v1/members/me` → 200, `200-1`, "유저1님의 정보입니다.", `data` 에 회원 id·날짜·이름
    - `t7` 내 정보, 로그인하지 않음 — 인증 정보 없이 요청 → 401, `401-1`, "로그인 후 이용해주세요."
- **설명**
  - 역할
    - 회원 테스트 `t6` : user1 의 apiKey 로 `GET /api/v1/members/me` 를 부르면 `200` / `200-1` "유저1님의 정보입니다." 와 회원 id·날짜·이름을 받는지 확인한다.
    - 회원 테스트 `t7` : 인증 정보 없이 부르면 `401` / `401-1` "로그인 후 이용해주세요." 인지 확인한다. 참조에 없는 테스트로, 강의의 "로그인 안했을 때" 경우다.
  - 실패 이유 : `GET /api/v1/members/me` 를 처리할 메서드가 없어 두 테스트 모두 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [040 커밋](https://github.com/jhs512/p-14181-2/commit/6b3d07b56a7a19b63e334bc5e6be64f96e1dcf61) `ApiV1MemberControllerTest.java`

### 027-2 내 정보 API

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0d9c5bbb545dfcfe378d8bd6601b6c745c795cd8)**
- **원인** : 027-1 테스트가 "내 정보" API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.me()` — `GET /api/v1/members/me`, `rq.getActor()` 로 찾은 회원을 `MemberDto` 로 응답
  - 수정 : 회원 컨트롤러에 `Rq` 주입, `org.springframework.web.bind.annotation` 개별 import 를 `*` 로
- **설명**
  - 역할
    - `ApiV1MemberController.me()` : `rq.getActor()` 로 찾은 요청자를 `MemberDto` 로 돌려준다. 요청자 확인은 `Rq` 가 하므로 로그인하지 않았거나 키가 틀리면 다른 API 와 똑같이 `401-1`·`401-2`·`401-3` 으로 응답한다.
  - 해결 : 클라이언트가 인증 정보만으로 지금 로그인한 사람이 누구인지 알 수 있고, 027-1 테스트가 통과한다. 회원 id 를 주소에 넣지 않고 `/me` 로 하므로 대상은 언제나 요청한 본인이라 남의 정보를 볼 수 없다. 실행 확인 : user2 의 키로 요청 → `200` / "유저2님의 정보입니다.", 인증 정보 없이 → `401-1`. 41\~47강(로컬 스토리지, XSS 로 apiKey 를 빼앗기는 시나리오, 쿠키와 HttpOnly 쿠키, 앱은 헤더·웹은 쿠키)은 코드 변경이 없어 단계로 만들지 않았다.
  - 강사 저장소 : [040-2 커밋](https://github.com/jhs512/p-14181-2/commit/705d7d8da1cc83847536b36ca4d81c734498c1d8) `ApiV1MemberController.java`

### 028-1 로그인 쿠키 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a74d3d0db879e92ffefef69fcbe5c52b3203a15e)**
- **원인** : 브라우저는 로그인으로 받은 apiKey 를 로컬 스토리지에 저장하는데, 로컬 스토리지는 자바스크립트로 읽을 수 있어 XSS 공격으로 apiKey 를 빼앗길 수 있다(42·43강). 쿠키는 서버가 `Set-Cookie` 로 만들 수 있고 요청마다 브라우저가 자동으로 보내 준다(44강). 로그인할 때 apiKey 를 쿠키로도 내려 주도록 테스트를 먼저 적는다.
- **작업**
  - 수정 : 로그인 테스트(`t3`) — 응답에 `apiKey` 쿠키가 있고, 그 값이 회원의 apiKey 인지 검사
- **설명**
  - 역할
    - 회원 테스트 `t3`(로그인) : 응답에 `apiKey` 쿠키가 있고 그 값이 회원의 apiKey 인지 확인한다. `andExpect` 에 람다를 넘겨 `MvcResult` 로 응답 객체(`MockHttpServletResponse`)를 직접 검사한다.
  - 실패 이유 : 아직 쿠키를 만들지 않아 `getCookie("apiKey")` 가 `null` 이라 `NullPointerException: Cannot invoke "jakarta.servlet.http.Cookie.getValue()" because "apiKeyCookie" is null` 로 실패한다.
  - 강사 저장소 : [048 커밋](https://github.com/jhs512/p-14181-2/commit/fb0e54c650f34cf25122339b71cb3047f538fd58) `ApiV1MemberControllerTest.java`

### 028-2 로그인 때 apiKey 쿠키 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e6aec64604f5270987980b727b9c78c4192d9477)**
- **원인** : 028-1 테스트가 로그인 응답에 `apiKey` 쿠키를 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.login`
    - 이전 : `login(reqBody)`
    - 이후 : `login(reqBody, HttpServletResponse response)` — 로그인에 성공하면 `response.addCookie(new Cookie("apiKey", member.getApiKey()))`
- **설명**
  - 역할
    - `ApiV1MemberController.login` : 매개변수로 받은 `HttpServletResponse`(스프링 MVC 가 요청마다 만드는 받은 편지·보낼 편지 한 쌍 중 보낼 편지, 48강)에 `addCookie` 로 `Set-Cookie: apiKey=...` 헤더를 붙인다. 응답 본문의 `data.apiKey` 는 그대로 둬서, 쿠키를 못 쓰는 앱은 본문의 apiKey 를 `Authorization` 헤더로 보내면 된다(47강).
  - 해결 : 브라우저가 로그인 응답의 쿠키를 저장했다가 이후 요청에 자동으로 붙일 수 있다. 자바스크립트로 apiKey 를 로컬 스토리지에 두지 않아도 된다. 028-1 테스트가 통과한다. 실행 확인 : user2 로그인 → `200`, 응답 헤더 `Set-Cookie: apiKey=<UUID>`.

    ```mermaid
    sequenceDiagram
      participant B as 브라우저
      participant S as 서버
      B->>S: POST /api/v1/members/login
      S-->>B: 200, Set-Cookie apiKey=UUID, 본문 data.apiKey
      Note over B: 쿠키 저장
      B->>S: 이후 요청, Cookie apiKey=UUID 자동 첨부
    ```
  - 강사 저장소 : [048-2 커밋](https://github.com/jhs512/p-14181-2/commit/fccf4787351050c6000ef5eaad59b830648b74b3) `ApiV1MemberController.java`

### 028-3 쿠키 생성 코드를 Rq 로 옮김

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8825096230771eb2dae49d61208b5632a4fbc597)**
- **원인** : 쿠키를 만드는 코드(`HttpServletResponse` 를 매개변수로 받아 `new Cookie(...)` 를 `addCookie`)는 앞으로 다른 곳에서도 쓰이고, 쿠키 설정(경로, HttpOnly 등)이 붙으면 더 길어진다. 요청을 읽는 일처럼 응답에 쓰는 일도 `Rq` 에 모은다.
- **작업**
  - 추가 : `Rq.setCookie(name, value)`, `Rq` 에 `HttpServletResponse resp` 주입
  - 수정 : `ApiV1MemberController.login`
    - 이전 : `login(reqBody, HttpServletResponse response)` + `response.addCookie(new Cookie("apiKey", ...))`
    - 이후 : `login(reqBody)` + `rq.setCookie("apiKey", member.getApiKey())`
- **설명**
  - 역할
    - `Rq.setCookie(name, value)` : 쿠키를 만들어 응답에 붙이는 한 곳. `Rq` 는 싱글톤이지만 주입된 `HttpServletResponse` 도 `HttpServletRequest` 처럼 프록시라서 지금 요청의 응답 객체로 연결된다(022 참고).
    - `ApiV1MemberController.login` : `HttpServletResponse` 를 받지 않고 `rq.setCookie("apiKey", ...)` 만 부른다. 쓰이지 않는 `Cookie`, `HttpServletResponse` import 는 남아 있다(참조와 같음).
  - 해결 : 요청을 읽는 일처럼 응답에 쿠키를 쓰는 일도 `Rq` 에 모여, 쿠키 설정이 늘어나도 이 메서드만 고치면 된다. 동작이 바뀌지 않는 리팩터링이라 테스트를 바꾸지 않고 모두 통과한다. 실행 확인 : user2 로그인 → `200`, `Set-Cookie: apiKey=<UUID>` (028-2 와 같음).
  - 강사 저장소 : [048-3 커밋](https://github.com/jhs512/p-14181-2/commit/bf93e7f3c71c936935055b244f2f7ab73baa8a0b) `Rq.java`, `ApiV1MemberController.java`

### 029-1 쿠키 경로·HttpOnly 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/08851db5fda0fbff3e4810208fe6025b4547002e)**
- **원인** : 지금 쿠키에는 경로(path)와 HttpOnly 설정이 없다.
  - 경로가 없으면 브라우저는 쿠키를 만든 요청의 경로(`/api/v1/members`) 아래에만 쿠키를 보내므로, 글 API(`/api/v1/posts`)에는 apiKey 쿠키가 가지 않는다.
  - HttpOnly 가 아니면 자바스크립트(`document.cookie`)로 쿠키를 읽을 수 있어 XSS 로 빼앗길 수 있다(46강).
  - 두 설정을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 로그인 테스트(`t3`) — `apiKey` 쿠키의 `path` 가 `/`, `HttpOnly` 가 `true` 인지 검사
- **설명**
  - 역할
    - 회원 테스트 `t3`(로그인) : `apiKey` 쿠키의 `path` 가 `/` 이고 `HttpOnly` 가 `true` 인지 확인한다.
  - 실패 이유 : 쿠키에 경로가 없어 `expected: "/" but was: null` 로 실패한다.
  - 강사 저장소 : [049 커밋](https://github.com/jhs512/p-14181-2/commit/a39192eec31e21bc7dea648488d01301ca229839) `ApiV1MemberControllerTest.java`

### 029-2 쿠키 경로·HttpOnly 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/5ea10e83ae01eb5184a43e968fc2c35f4a373c70)**
- **원인** : 029-1 테스트가 `apiKey` 쿠키에 `path=/` 와 `HttpOnly` 를 요구한다.
- **작업**
  - 수정 : `Rq.setCookie` — 쿠키를 만든 뒤 `setPath("/")`, `setHttpOnly(true)` 를 설정하고 응답에 추가
- **설명**
  - 역할
    - `Rq.setCookie` : 모든 쿠키에 `path=/` 와 `HttpOnly` 를 붙인다.
      - `path=/` : 사이트의 모든 경로 요청에 쿠키가 따라간다(50강). 경로가 없으면 쿠키를 만든 요청의 경로(`/api/v1/members`) 아래에만 간다.
      - `HttpOnly` : 자바스크립트(`document.cookie`)로 읽을 수 없지만 브라우저는 여전히 자동으로 보낸다. HttpOnly 쿠키 = 로컬 스토리지의 영속성 + 자동 전송 + XSS 방어(46강).
  - 해결 : apiKey 쿠키가 글 API 에도 따라가고 XSS 로 읽히지 않는다. 쿠키 설정이 `Rq.setCookie` 한곳에 있어서(028-3) 컨트롤러는 바꾸지 않았고, 029-1 테스트가 통과한다. 실행 확인 : user2 로그인 → `Set-Cookie: apiKey=<UUID>; Path=/; HttpOnly`. 이 쿠키만 담아 `/api/v1/members/me`, `/api/v1/posts` 를 부르면 아직 서버가 쿠키를 읽지 않아 `401-1` 이다(030 에서 다룬다).

    ```mermaid
    flowchart LR
      subgraph 이전
        C1["apiKey 쿠키 (경로 없음)"] -->|"보냄"| M1["/api/v1/members/..."]
        C1 -.->|"안 보냄"| P1["/api/v1/posts"]
      end
      subgraph 이후
        C2["apiKey 쿠키 (Path=/, HttpOnly)"] -->|"보냄"| M2["/api/v1/members/..."]
        C2 -->|"보냄"| P2["/api/v1/posts"]
      end
    ```
  - 강사 저장소 : [049-2 커밋](https://github.com/jhs512/p-14181-2/commit/c1f1be2d0ccebeeb1e448c13683e6437422256cf) `Rq.java`

### 030-1 쿠키 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1617e436fccd4125a2a6c3a865fdb1ab73a23fcf)**
- **원인** : 브라우저는 로그인 뒤 모든 요청에 apiKey 쿠키를 자동으로 붙이지만, 서버는 `Authorization` 헤더만 본다. 웹(쿠키)과 앱(헤더) 모두에서 쓸 수 있게 쿠키로도 인증되도록 테스트를 먼저 적는다(47강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t8`("내 정보, with apiKey Cookie") — `Authorization` 헤더 없이 `apiKey` 쿠키만 담아 `GET /api/v1/members/me` → 200, "유저1님의 정보입니다."
- **설명**
  - 역할
    - 회원 테스트 `t8` : `Authorization` 헤더 없이 `apiKey` 쿠키만 담아 `GET /api/v1/members/me` 를 부르면 `200` / "유저1님의 정보입니다." 인지 확인한다.
  - 실패 이유 : `Rq` 가 쿠키를 보지 않아 인증 정보가 없다고 보고 `Status expected:<200> but was:<401>` 로 실패한다.
  - 강사 저장소 : [051 커밋](https://github.com/jhs512/p-14181-2/commit/7e5b9df6fb33b2ea4d7e3991f5bbba824783ff93) `ApiV1MemberControllerTest.java`

### 030-2 apiKey 쿠키로도 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f44e35ac59b2667b9c35822afd8a899b7ad306cf)**
- **원인** : 030-1 테스트가 `Authorization` 헤더가 없으면 `apiKey` 쿠키로 인증하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : `Authorization` 헤더만 확인. 없으면 `401-1`
    - 이후 : 헤더가 있으면 지금처럼 `Bearer` 형식을 확인해 apiKey 를 꺼내고, 없으면 `req.getCookies()` 에서 이름이 `apiKey` 인 쿠키 값을 찾는다. 둘 다 없으면(빈 값) `401-1`
- **설명**
  - 역할
    - `Rq.getActor()` : 헤더가 있으면 지금처럼 `Bearer` 형식을 확인해 apiKey 를 꺼내고, 없으면 `req.getCookies()` 에서 이름이 `apiKey` 인 쿠키 값을 찾는다. `req.getCookies()` 는 쿠키가 하나도 없으면 빈 배열이 아니라 `null` 이라 먼저 `null` 을 확인한다(031-1 에서 `Optional` 로 바꾼다). 둘 다 없으면 `401-1`.
  - 해결 : 앱은 헤더로, 웹 브라우저는 자동으로 붙는 쿠키로 인증할 수 있다(헤더 우선, 47강). 030-1 을 포함해 모든 테스트가 통과하고, 이 단계의 `Rq` 는 참조 051-2 의 `Rq` 와 똑같다. 실행 확인 : user2 로그인으로 받은 쿠키만 담아(헤더 없이) 요청 → `/api/v1/members/me` `200` "유저2님의 정보입니다.", 글 작성 `201` `"authorName":"유저2"`.

    ```mermaid
    flowchart TD
      A["getActor()"] --> B{"Authorization 헤더 있나"}
      B -->|"예"| C["Bearer 확인 후 apiKey 꺼냄"]
      B -->|"아니오"| D["apiKey 쿠키 값 찾기"]
      C --> E{"apiKey 비었나"}
      D --> E
      E -->|"예"| F["401-1 로그인 후 이용해주세요"]
      E -->|"아니오"| G["findByApiKey, 없으면 401-3"]
    ```
  - 강사 저장소 : [051-2 커밋](https://github.com/jhs512/p-14181-2/commit/95e3044dd2e1badc11c91cb7f5e7d0e44d5d4132) `Rq.java`

### 031-1 쿠키 목록 null 처리를 Optional 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/215bc02b977c0fdd825ddc5ada208f55c0d8b543)**
- **원인** : 쿠키 목록이 `null` 일 때를 삼항 연산자로 따로 처리해서 코드가 두 갈래로 나뉜다. 또 이름이 `apiKey` 이지만 값이 빈 쿠키를 만나면 그대로 빈 값을 쓴다.
- **작업**
  - 수정 : `Rq.getActor()` 의 쿠키 찾기
    - 이전 : `req.getCookies() == null ? "" : Arrays.stream(req.getCookies())...`
    - 이후 : `Arrays.stream(Optional.ofNullable(req.getCookies()).orElse(new Cookie[0]))...` + 값이 비어 있지 않은 쿠키만 고른다
- **설명**
  - 역할
    - `Rq.getActor()` 의 쿠키 찾기 : `Optional.ofNullable(req.getCookies()).orElse(new Cookie[0])` 이 `null` 을 빈 배열로 바꿔 주므로, 쿠키가 없을 때도 같은 스트림 코드가 그대로 돈다(결과는 `orElse("")`). 값이 비어 있지 않은 `apiKey` 쿠키만 고른다.
  - 해결 : 삼항 연산자로 갈라졌던 코드가 한 갈래가 되고, 값이 빈 `apiKey` 쿠키를 그대로 쓰지 않는다. 테스트를 바꾸지 않았고 모두 통과한다. 실행 확인 : 로그인 쿠키만 담아 내 정보·글 작성 → `200`, `201` (030-2 와 같음).
  - 강사 저장소 : [052 커밋](https://github.com/jhs512/p-14181-2/commit/53c6efff0fc949e940ad2f9c90a590b5430fc65b) `Rq.java`

### 031-2 쿠키 값 읽기를 메서드로 분리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/762dc8f8e5c440f62d4b141800b457e8aa916f9d)**
- **원인** : `getActor()` 안에 "이름으로 쿠키 값 찾기" 코드가 그대로 들어 있어, 인증 흐름(헤더 → 쿠키 → 회원 조회)이 한눈에 들어오지 않는다. 다른 쿠키를 읽을 때도 같은 코드를 또 써야 한다.
- **작업**
  - 추가 : `Rq.getCookieValue(name, defaultValue)` — 이름이 같고 값이 비어 있지 않은 첫 쿠키의 값, 없으면 `defaultValue`
  - 수정 : `Rq.getActor()` 의 쿠키 찾기
    - 이전 : 스트림 코드를 직접 작성
    - 이후 : `getCookieValue("apiKey", "")`
- **설명**
  - 역할
    - `Rq.getCookieValue(name, defaultValue)` : 이름이 같고 값이 비어 있지 않은 첫 쿠키의 값을 돌려주고, 없으면 `defaultValue` 를 돌려준다. 기본값을 받으므로 부르는 쪽에서 `null` 을 신경 쓰지 않아도 된다.
    - `Rq.getActor()` : 쿠키 찾기를 `getCookieValue("apiKey", "")` 한 줄로 부른다.
  - 해결 : `getActor()` 에서 인증 흐름(헤더 → 쿠키 → 회원 조회)이 한눈에 보이고, 다른 쿠키를 읽을 때도 같은 메서드를 쓰면 된다. 테스트를 바꾸지 않았고 모두 통과한다. 실행 확인 : 로그인 쿠키만 담아 내 정보·글 작성 → `200`, `201`.
  - 강사 저장소 : [052-2 커밋](https://github.com/jhs512/p-14181-2/commit/dcd3f595e04e26eb06f0d59dea5ce234f2568f6a) `Rq.java`

### 031-3 헤더 값 읽기를 메서드로 분리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6c791998cf82d9399c8b1d5a4e82f7c9fade9fec)**
- **원인** : 쿠키는 `getCookieValue` 로 읽는데 헤더는 `req.getHeader` 결과를 `null`·빈 문자열과 직접 비교한다. 헤더도 같은 모양의 메서드로 읽으면 `getActor()` 가 더 간단해진다.
- **작업**
  - 추가 : `Rq.getHeader(name, defaultValue)` — 헤더 값이 있고 비어 있지 않으면 그 값, 아니면 `defaultValue`
  - 수정 : `Rq.getActor()` 의 헤더 읽기
    - 이전 : `req.getHeader("Authorization")` + `headerAuthorization != null && !headerAuthorization.isBlank()`
    - 이후 : `getHeader("Authorization", "")` + `!headerAuthorization.isBlank()`
- **설명**
  - 역할
    - `Rq.getHeader(name, defaultValue)` : 헤더 값을 읽어, 없거나 비어 있으면 기본값을 돌려준다. 쿠키를 읽는 `getCookieValue` 와 같은 모양이다.
    - `Rq.getActor()` : 헤더가 있으면 Bearer 형식을 확인해 키를 꺼내고, 없으면 쿠키에서 꺼낸 뒤 그 키로 회원을 찾는다. `null` 비교가 빠져 이 흐름만 남는다.
  - 해결 : 헤더와 쿠키를 같은 방식으로 읽게 되어 `getActor()` 가 간단해졌다. 동작은 그대로라 테스트를 바꾸지 않았고 31개 모두 통과한다. 실행해도 `Bearer <user2 키>` → `200`, 접두어 없이 키만 → `401-2`, `Bearer wrong-api-key` → `401-3`, 인증 정보 없음 → `401-1`, 쿠키 `apiKey=<user1 키>` → `200`, 쿠키로 남의 글 수정 → `403-1` 로 전과 같다.

    ```mermaid
    flowchart TD
      A["getActor"] --> B["getHeader Authorization"]
      B -->|"값 있음"| C["Bearer 형식 확인 후 키 꺼냄"]
      B -->|"빈 문자열"| D["getCookieValue apiKey"]
      C -->|"Bearer 아님"| X2["401-2"]
      C --> E["키가 비었나"]
      D --> E
      E -->|"비었음"| X1["401-1"]
      E -->|"있음"| F["apiKey 로 회원 조회"]
      F -->|"없음"| X3["401-3"]
      F -->|"있음"| G["회원 반환"]
    ```
  - 강사 저장소 : [052-3 커밋](https://github.com/jhs512/p-14181-2/commit/b3c87fe770a91499715516ead2e16cb4fc93afc4) `Rq.java`

### 032-1 샘플 회원 apiKey 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/73a5c721198b6f2fdb8fbde3dcdc66135e7c0804)**
- **원인** : 샘플 회원의 apiKey 가 실행할 때마다 바뀌는 무작위 UUID 라서, Postman 이나 OpenAPI 문서로 테스트할 때마다 로그인해서 키를 다시 받아야 한다. 개발 편의를 위해 샘플 회원 다섯 명은 apiKey 를 username 과 같게 하는 것을 먼저 테스트로 적는다(53강).
- **작업**
  - 추가 : `MemberServiceTest.t3`("개발·테스트 환경의 샘플 회원은 apiKey 가 username 과 같다") — system, admin, user1, user2, user3 의 apiKey 가 각자의 username 인지 검사
- **설명**
  - 역할
    - `MemberServiceTest.t3` : 샘플 회원 다섯 명(system, admin, user1, user2, user3)의 apiKey 가 각자의 username 과 같은지 확인한다.
  - 실패 이유 : 샘플 회원도 가입할 때 받은 무작위 UUID 를 그대로 쓰므로 `expected: "system" but was: "<UUID>"` 로 실패한다. 회원마다 apiKey 가 다른지 보는 `t1` 은 username 이 유니크하므로 바꾼 뒤에도 통과해야 한다.
  - 강사 저장소 : 테스트 없음, 구현은 [053 커밋](https://github.com/jhs512/p-14181-2/commit/4916984554d46d3018e9837bc1f03c702894f85e)

### 032-2 샘플 회원 apiKey 를 username 과 같게

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f8a1c71c1158d793c75024547fb5cd67a93f3f04)**
- **원인** : 032-1 테스트가 샘플 회원 다섯 명의 apiKey 를 username 과 같게 하라고 요구한다.
- **작업**
  - 추가 : `Member.modifyApiKey(apiKey)`
  - 수정 : `BaseInitData.work1()` — 다섯 회원을 가입시킨 뒤 각자 `modifyApiKey(getUsername())`
- **설명**
  - 역할
    - `Member.modifyApiKey(apiKey)` : 회원의 apiKey 를 바꾼다.
    - `BaseInitData.work1()` : 샘플 회원 다섯 명을 가입시킨 뒤 apiKey 를 각자의 username 으로 바꾼다. `@Transactional` 이라 메서드가 끝날 때 바뀐 apiKey 가 더티 체킹으로 저장된다.
  - 해결 : 샘플 회원은 로그인 없이 username 을 apiKey 로 쓸 수 있어 Postman·OpenAPI 문서로 바로 시험할 수 있다. 032-1 테스트와 기존 테스트가 모두 통과하고, 로그인 없이 `Authorization: Bearer user2` 로 내 정보 → `200` "유저2님의 정보입니다." 가 나온다. 다만 운영 환경에서도 바뀌면 누구나 다른 사람인 척할 수 있어 033 에서 운영 모드가 아닐 때만 바꾸게 한다. 참조처럼 쓰지 않는 `lombok.Setter` import 가 `Member` 에 들어갔다.
  - 강사 저장소 : [053 커밋](https://github.com/jhs512/p-14181-2/commit/4916984554d46d3018e9837bc1f03c702894f85e) `BaseInitData.java`, `Member.java`

### 033-1 운영 모드가 아닐 때만 샘플 apiKey 변경

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d2f5f1d9112f67793194c5f28b664d0c2e476427)**
- **원인** : 운영 환경에서도 샘플 회원의 apiKey 가 username 이 되면, username 만 알면 누구나 그 회원인 척할 수 있다. apiKey 를 username 으로 바꾸는 일은 운영 모드가 아닐 때만 해야 한다(54강).
- **작업**
  - 추가 : `AppConfig`(`com.back.global.app`) — 생성자로 `Environment` 를 받아 static 필드에 넣고, `isDev()`, `isTest()`, `isProd()`, `isNotProd()` static 메서드 제공
  - 수정 : `BaseInitData.work1()`
    - 이전 : `memberX.modifyApiKey(memberX.getUsername())`
    - 이후 : `if (AppConfig.isNotProd()) memberX.modifyApiKey(memberX.getUsername())`
- **설명**
  - 역할
    - `AppConfig` : 스프링의 `Environment` 를 static 필드에 담아 `isDev()`, `isTest()`, `isProd()`, `isNotProd()` 로 지금 프로필을 알려 준다. 어디서든 주입 없이 `AppConfig.isNotProd()` 처럼 부를 수 있고 `environment.matchesProfiles("prod")` 보다 읽기 쉽다. static 필드는 롬복의 생성자 주입으로 채울 수 없어 생성자를 직접 만들어 넣는다. `isTest()` 는 `matchesProfiles("test")` 로 판단한다.
    - `BaseInitData.work1()` : 운영 모드가 아닐 때만 샘플 회원 다섯 명의 apiKey 를 username 으로 바꾼다.
  - 해결 : 운영 모드에서는 샘플 회원도 UUID apiKey 를 그대로 써서, username 만 알고 다른 회원인 척할 수 없다. 운영 모드는 테스트로 띄우기 어려워 실행으로 확인했다 : `dev` 프로필이면 user2 로그인 응답의 apiKey 가 `user2`, `--spring.profiles.active=prod` 이면 `<UUID>`. 기존 테스트(테스트 모드에서 apiKey 가 username)도 그대로 통과한다.

    ```mermaid
    flowchart LR
      A["샘플 회원 가입, UUID apiKey"] --> B["AppConfig.isNotProd"]
      B -->|"dev, test"| C["apiKey 를 username 으로"]
      B -->|"prod"| D["UUID 그대로"]
    ```
  - 강사 저장소 : [054 커밋](https://github.com/jhs512/p-14181-2/commit/38cd64f4f293d8080fc9ea1c8e8cc81a5be5d666) `AppConfig.java`, `BaseInitData.java` (결정 사항 15)

### 033-2 환경 설정을 세터 주입으로 받기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/374c1ba0ea1f7ec0bca42e83307af3e5b1d64649)**
- **원인** : static 필드에 의존성을 넣는 방법은 생성자 말고 세터로도 할 수 있다(54강). 강의는 두 방법을 차례로 보여 준다.
- **작업**
  - 수정 : `AppConfig` 의 `Environment` 주입 방식
    - 이전 : 생성자 `AppConfig(Environment environment)`
    - 이후 : `@Autowired public void setEnvironment(Environment environment)`
- **설명**
  - 역할
    - `AppConfig.setEnvironment(environment)` : 스프링이 빈을 만든 뒤 `@Autowired` 가 붙은 이 세터를 불러 `Environment` 를 넣는다. 세터는 static 이 아닌 인스턴스 메서드이고, 그 안에서 static 필드 `AppConfig.environment` 에 대입한다.
  - 해결 : 생성자 대신 세터로도 static 필드를 채울 수 있음을 보였다(54강). 동작은 같아 테스트를 바꾸지 않았고 모두 통과하며, 실행해도 `dev` → apiKey `user2`, `prod` → `<UUID>` 로 033-1 과 같다.
  - 강사 저장소 : [054-2 커밋](https://github.com/jhs512/p-14181-2/commit/4fd65d57f7a3ff6f6aec5faf8b4ed3c77a0bba84) `AppConfig.java`

### 034-1 로그아웃 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b633d5759f7999409d863a0a905595b55319767d)**
- **원인** : apiKey 쿠키는 HttpOnly 라서 브라우저의 자바스크립트로는 지울 수 없다. 오직 서버(백엔드)만 같은 이름의 쿠키를 만료시켜 지울 수 있으므로 로그아웃 API 가 필요하다(55강). 먼저 테스트로 적는다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t9`("로그아웃") — `DELETE /api/v1/members/logout` → 200, `200-1`, "로그아웃 되었습니다.", 응답의 `apiKey` 쿠키가 값 없음·`Max-Age=0`·`path=/`·HttpOnly
  - 수정 : `MockMvcRequestBuilders` 의 `get`, `post` 개별 import 를 `*` 로
- **설명**
  - 역할
    - `ApiV1MemberControllerTest.t9`(참조 이름 `t6`) : `DELETE /api/v1/members/logout` 이 `200-1` "로그아웃 되었습니다." 를 주고, 응답의 `apiKey` 쿠키가 값 없음·`Max-Age=0`·`path=/`·HttpOnly 인지 확인한다. 브라우저는 `Max-Age=0` 쿠키를 받으면 같은 이름·경로의 쿠키를 지우므로, 만들 때와 같은 `path=/` 여야 한다.
  - 실패 이유 : 로그아웃 메서드가 없어 요청이 정적 리소스 처리기로 가므로 `Handler type expected:<...ApiV1MemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [055 커밋](https://github.com/jhs512/p-14181-2/commit/aa59dbddfcad595dc4e0c0cab5e15ef868d66543) `ApiV1MemberControllerTest.java`

### 034-2 로그아웃

- **[링크](https://github.com/bin0421/NewSBB-6/commit/8b4bd7195e5742d7e277dacd28168ea48b59b98b)**
- **원인** : 034-1 테스트가 로그아웃 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1MemberController.logout()` — `DELETE /api/v1/members/logout`, `rq.deleteCookie("apiKey")` 후 "로그아웃 되었습니다."
  - 추가 : `Rq.deleteCookie(name)` — 값이 빈 쿠키를 `path=/`, HttpOnly, `maxAge=0` 으로 응답에 추가
  - 삭제 : 회원 컨트롤러의 쓰이지 않던 `Cookie`, `HttpServletResponse` import
- **설명**
  - 역할
    - `ApiV1MemberController.logout()` : `DELETE /api/v1/members/logout` 을 받아 `apiKey` 쿠키를 지우게 하고 "로그아웃 되었습니다." 로 답한다.
    - `Rq.deleteCookie(name)` : 값이 빈 같은 이름의 쿠키를 `path=/`, HttpOnly, `maxAge=0` 으로 응답에 실어 브라우저가 지우게 한다.
  - 해결 : HttpOnly 라 자바스크립트로 지울 수 없던 apiKey 쿠키를 서버가 만료시켜 지운다. 034-1 테스트가 통과한다. 로그아웃은 서버의 상태를 바꾸지 않고 브라우저에 지우라고 알릴 뿐이라, 헤더로 apiKey 를 보내는 앱은 자기가 저장한 키를 직접 지워야 한다. 실행 확인(curl 쿠키 저장소) : 로그아웃 응답이 `Set-Cookie: apiKey=; Expires=Thu, 01 Jan 1970 00:00:10 GMT; Path=/; HttpOnly`(톰캣은 `Max-Age=0` 을 과거 만료 시각으로 적는다)이고, 그 뒤 내 정보는 `401-1` "로그인 후 이용해주세요." 다. 56강(OpenAPI 문서에서도 쿠키 덕분에 로그인·로그아웃이 된다)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    sequenceDiagram
      participant 브라우저
      participant 서버 as ApiV1MemberController
      브라우저->>서버: POST 로그인 user2
      서버-->>브라우저: Set-Cookie apiKey=user2, HttpOnly
      브라우저->>서버: DELETE /api/v1/members/logout, 쿠키 apiKey
      서버-->>브라우저: Set-Cookie apiKey 빈 값, Max-Age 0
      Note over 브라우저: apiKey 쿠키 삭제
      브라우저->>서버: GET 내 정보, 쿠키 없음
      서버-->>브라우저: 401-1
    ```
  - 강사 저장소 : [055-2 커밋](https://github.com/jhs512/p-14181-2/commit/67cda82c65d7c02b4cf90c5ffe8eb1d5d4db56db) `ApiV1MemberController.java`, `Rq.java`

### 035-1 OpenAPI 문서에 Bearer 인증 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/fe82ed59f63046b89820bfa0424ead57b9e35a3b)**
- **원인** : OpenAPI 문서(Swagger UI)에서 API 를 직접 호출할 때 `Authorization` 헤더를 넣을 방법이 없다. 쿠키를 쓰면 문서에서 로그인한 뒤 호출할 수는 있지만(56강), 앱처럼 헤더로 인증하는 경우도 문서에서 시험할 수 있어야 한다(57강).
- **작업**
  - 추가 : `SpringDocConfig` 에 `@SecurityScheme(name = "bearerAuth", type = HTTP, scheme = "bearer", bearerFormat = "JWT")`
- **설명**
  - 역할
    - `SpringDocConfig` 의 `@SecurityScheme(name = "bearerAuth", ...)` : OpenAPI 문서에 Bearer 토큰 인증 방식을 등록한다. Swagger UI 에 Authorize 버튼이 생기고, 거기에 입력한 값은 `Authorization: Bearer <값>` 으로 붙게 된다.
  - 해결 : 헤더로 인증하는 API 도 문서에서 시험할 준비가 됐다. `/v3/api-docs/apiV1` 의 `components.securitySchemes` 에 `"bearerAuth":{"type":"http","scheme":"bearer","bearerFormat":"JWT"}` 가 생긴다. 다만 각 API 가 이 방식을 쓴다는 `security` 항목이 아직 없어 입력한 값이 요청에 붙지 않는다(035-2 에서 다룬다). 문서 설정만 바뀌어 테스트는 그대로 통과한다.
  - 강사 저장소 : [057 커밋](https://github.com/jhs512/p-14181-2/commit/99fd47ae0e9d38814d929f8dfb67d7a27a02468e) `SpringDocConfig.java`

### 035-2 컨트롤러에 OpenAPI 인증 요구 적용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a13bc34728112bf64187dc1cadc5091b3a5bf7b1)**
- **원인** : 035-1 에서 인증 방식을 등록했지만, 각 API 가 그 방식을 쓴다고 표시하지 않아 Swagger UI 에서 입력한 값이 요청에 붙지 않는다.
- **작업**
  - 추가 : 회원·글·댓글 컨트롤러 클래스에 `@SecurityRequirement(name = "bearerAuth")`
- **설명**
  - 역할
    - `@SecurityRequirement(name = "bearerAuth")` : 회원·글·댓글 컨트롤러 클래스에 붙어, 그 클래스의 모든 API 가 `bearerAuth` 인증 방식을 쓴다고 문서에 표시한다.
  - 해결 : 이제 Swagger UI 의 Authorize 에 apiKey(샘플 회원은 `user1` 등)를 넣으면 모든 요청에 `Authorization: Bearer <값>` 이 붙는다. `/v3/api-docs/apiV1` 의 API 14개에 `"security":[{"bearerAuth":[]}]` 가 생긴다. 문서 설정만 바뀌어 테스트는 그대로 통과한다. 58강(글 쓰기에서 인증이 처리되는 흐름 설명)은 코드 변경이 없어 단계로 만들지 않았다.
  - 강사 저장소 : [057-2 커밋](https://github.com/jhs512/p-14181-2/commit/e9d283e9f210c18afe77a81bfd98660ab7270cc5) `ApiV1MemberController.java`, `ApiV1PostController.java`, `ApiV1PostCommentController.java`

### 036 쿠키 삭제를 setCookie 로 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/248bc17778dc49140f7acfa05285460747e09319)**
- **원인** : `setCookie` 와 `deleteCookie` 가 쿠키를 만들고 경로·HttpOnly 를 설정하는 코드를 따로 갖고 있다. 둘의 차이는 "값이 있느냐, 없어서 지우느냐"뿐이다.
- **작업**
  - 수정 : `Rq.setCookie(name, value)` — `value` 가 `null` 이면 빈 문자열로 바꾸고, 값이 비어 있으면 `maxAge=0`(삭제)
  - 수정 : `Rq.deleteCookie(name)`
    - 이전 : 쿠키를 직접 만들어 `path=/`, HttpOnly, `maxAge=0` 설정
    - 이후 : `setCookie(name, null)`
- **설명**
  - 역할
    - `Rq.setCookie(name, value)` : 쿠키의 경로(`/`)·HttpOnly 를 정하는 한 곳. `value` 가 `null` 이면 빈 문자열로 바꾸고, 값이 비어 있으면 `maxAge=0` 인 삭제 쿠키를 만든다.
    - `Rq.deleteCookie(name)` : `setCookie(name, null)` 을 부를 뿐이다.
  - 해결 : 만들 때와 지울 때 같은 코드로 쿠키를 만드니, 앞으로 설정이 바뀌어도 둘이 어긋나지 않는다(경로가 다르면 브라우저가 다른 쿠키로 보고 지우지 않는다). 동작은 같아 테스트를 바꾸지 않았고 모두 통과하며, 로그인 → 내 정보 `200` → 로그아웃(`Set-Cookie: apiKey=; Expires=...1970...`) → 내 정보 `401-1` 로 034-2 와 같다. 만료 시간을 정하지 않은 로그인 쿠키는 세션 쿠키라 브라우저를 완전히 닫으면 사라지고, `Max-Age` 나 `Expires` 를 주면 그때까지 남는 영구 쿠키가 된다(59강). 60\~63강(액세스 토큰과 JWT 설명, apiKey 방식은 요청마다 DB 조회가 필요함)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      A["setCookie name, 값"] --> C["path=/, HttpOnly 설정"]
      B["deleteCookie name"] -->|"setCookie name, null"| C
      C -->|"값 있음"| D["세션 쿠키로 저장"]
      C -->|"빈 값"| E["maxAge 0, 삭제"]
    ```
  - 강사 저장소 : [059 커밋](https://github.com/jhs512/p-14181-2/commit/796e96a21b068a30ea0013cf34afe5f1557ae364) `Rq.java`

### 037-1 AuthTokenService 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7d17eb73a02d36d8e53145201234a5f62f717ccd)**
- **원인** : apiKey 로 인증하면 요청마다 `SELECT * FROM member WHERE api_key = ?` 를 실행해야 한다(61·62강). 서버가 시크릿 키만으로 위조 여부를 확인할 수 있는 JWT 액세스 토큰을 도입하기로 하고(63강), 토큰을 다룰 `AuthTokenService` 가 있어야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 추가 : `AuthTokenServiceTest.t1`("authTokenService 서비스가 존재한다.") — `AuthTokenService` 빈이 주입되는지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t1` : `AuthTokenService` 빈이 주입되는지 확인한다. JWT 액세스 토큰을 만들고 읽을 서비스가 있어야 한다는 첫 요구다.
  - 실패 이유 : `AuthTokenService` 클래스가 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다. 앞으로 apiKey 는 리프레시 토큰(액세스 토큰을 다시 받을 때 쓰는 오래가는 키)으로 쓰고, 짧게 쓰는 액세스 토큰은 JWT 로 만든다(60강).
  - 강사 저장소 : [064 커밋](https://github.com/jhs512/p-14181-2/commit/5c0c653c6d26b4feb005f89fe72b3b85acf7de7e) 일부 `AuthTokenServiceTest.java`

### 037-2 jjwt 라이브러리와 AuthTokenService 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/f8e0c08cc00dab072e9faea6e1ac3d97f47cd4cb)**
- **원인** : 037-1 테스트가 `AuthTokenService` 빈을 요구한다. JWT 를 만들고 검사하려면 라이브러리도 필요하다.
- **작업**
  - 추가 : `build.gradle.kts` 에 jjwt 0.13.0 — `jjwt-api`(implementation), `jjwt-impl`·`jjwt-jackson`(runtimeOnly)
  - 추가 : 빈 `AuthTokenService`(`@Service`)
- **설명**
  - 역할
    - `build.gradle.kts` 의 jjwt 0.13.0 : 코드는 `jjwt-api` 의 인터페이스만 쓰고(implementation), 실제 구현 `jjwt-impl` 과 JSON 직렬화 `jjwt-jackson` 은 실행할 때만 필요해 `runtimeOnly` 로 둔다.
    - `AuthTokenService` : JWT 액세스 토큰을 만들고 읽는 일을 맡을 서비스 빈. 아직 비어 있다.
  - 해결 : 037-1 테스트가 통과하고, `runtimeClasspath` 에 jjwt-api·impl·jackson 0.13.0 이 들어간다. JWT 를 만들려면 서명 키(시크릿 키), 서명 알고리즘, 담을 내용(클레임), 생성 시각(`iat`), 만료 시각(`exp`)이 필요하다(64강). 이것을 038 부터 채운다.
  - 강사 저장소 : [064 커밋](https://github.com/jhs512/p-14181-2/commit/5c0c653c6d26b4feb005f89fe72b3b85acf7de7e) `build.gradle.kts`, `AuthTokenService.java`

### 038 jjwt 로 JWT 생성 학습 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9428a547d13983a2973dfc8acce4e9938f36f532)**
- **원인** : 우리 코드로 JWT 를 만들기 전에, jjwt 라이브러리를 어떻게 쓰는지 테스트 코드로 익힌다(65강).
- **작업**
  - 추가 : `AuthTokenServiceTest.t2`("jjwt 최신 방식으로 JWT 생성, {name="Paul", age=23}") — 시크릿 키 문자열로 `Keys.hmacShaKeyFor` 키를 만들고, `Jwts.builder()` 에 내용(`claims`)·생성 시각(`issuedAt`)·만료 시각(1년 뒤)·서명(`signWith`)을 넣어 `compact()` 로 JWT 문자열을 만든다
- **설명**
  - 역할
    - `AuthTokenServiceTest.t2` : 시크릿 키 문자열로 `Keys.hmacShaKeyFor` 키를 만들고, `Jwts.builder()` 에 내용·`iat`·`exp`(1년 뒤)·서명을 넣어 `compact()` 한 JWT 문자열이 나오는지 확인한다. 우리 코드가 아니라 jjwt 사용법을 익히는 학습 테스트다.
  - 해결 : 처음부터 통과해 jjwt 로 JWT 를 만드는 법을 확인했다. 출력된 JWT 는 `헤더.내용.서명` 세 부분을 Base64URL 로 이은 문자열이라, 시크릿 키 없이 풀어도 헤더 `{"alg":"HS512"}`, 내용 `{"age":23,"name":"Paul","iat":...,"exp":...}` 가 보인다. 즉 JWT 는 암호화가 아니라 인코딩이므로 비밀번호 같은 민감한 정보를 넣으면 안 된다(65강). 대신 서명은 시크릿 키로만 만들 수 있어, 내용을 바꾸면 서명이 맞지 않아 위조를 알아챌 수 있다. 알고리즘을 정하지 않으면 jjwt 가 키 길이에 맞는 HMAC-SHA 를 고르는데, 이 키는 72바이트라 HS512 가 쓰였다.

    ```mermaid
    flowchart LR
      H["헤더 alg HS512"] --> J["헤더.내용.서명"]
      P["내용 name, age, iat, exp"] --> J
      H --> S["서명 HMAC-SHA512"]
      P --> S
      K["시크릿 키"] --> S
      S --> J
    ```
  - 강사 저장소 : [065 커밋](https://github.com/jhs512/p-14181-2/commit/2e1be12d4ad213287281402499421d0e132261dc) `AuthTokenServiceTest.java` (결정 사항 14)

### 039-1 JWT 생성 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/45a76ad1338f145a52444c8a73feea783b019297)**
- **원인** : 038 처럼 JWT 를 만들 때마다 키 생성, 시각 계산, 빌더 호출을 반복하기는 번거롭다. 시크릿 키·만료 시간(초)·내용만 주면 JWT 문자열을 돌려주는 유틸 함수를 테스트로 먼저 적는다(66강).
- **작업**
  - 추가 : `AuthTokenServiceTest.t3`("Ut.jwt.toString 를 통해서 JWT 생성, {name="Paul", age=23}") — `Ut.jwt.toString(secret, expireSeconds, Map.of("name", "Paul", "age", 23))` 가 빈 문자열이 아닌 JWT 를 돌려주는지 검사
  - 수정 : 시크릿 키와 만료 시간(1년, 초 단위)을 테스트 클래스 필드 `secret`, `expireSeconds` 로 빼고 `t2` 도 이 필드를 쓰게 함
- **설명**
  - 역할
    - `AuthTokenServiceTest.t3` : `Ut.jwt.toString(secret, expireSeconds, Map.of("name", "Paul", "age", 23))` 가 빈 문자열이 아닌 JWT 를 돌려주는지 확인한다.
    - 테스트 필드 `secret`, `expireSeconds` : `t2`, `t3` 가 같은 시크릿 키와 만료 시간(1년, 초 단위)을 쓰게 한다.
  - 실패 이유 : `com.back.standard.util` 패키지(`Ut`)가 없어 테스트 컴파일이 `package com.back.standard.util does not exist` 로 실패한다.
  - 강사 저장소 : [066 커밋](https://github.com/jhs512/p-14181-2/commit/1c8cb374af11ac373588fdb2e139ecc8e115c832) 일부 `AuthTokenServiceTest.java`

### 039-2 JWT 생성 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0e93f8da16c562fd2798a33593e7816ed1688136)**
- **원인** : 039-1 테스트가 `Ut.jwt.toString(secret, expireSeconds, body)` 를 요구한다.
- **작업**
  - 추가 : `Ut`(`com.back.standard.util`)와 중첩 클래스 `Ut.jwt` — `toString(secret, expireSeconds, body)` : `body` 의 항목을 클레임으로 담고, 지금 시각을 `iat`, 지금 + `expireSeconds` 초를 `exp` 로 하여 `secret` 으로 서명한 JWT 문자열을 돌려준다
- **설명**
  - 역할
    - `Ut.jwt.toString(secret, expireSeconds, body)` : 시크릿 키·만료 시간(초)·내용만 받아, 지금 시각을 `iat`, 지금 + `expireSeconds` 초를 `exp` 로 하여 서명한 JWT 문자열을 돌려준다. 키 생성·시각 계산·빌더 호출을 한곳에 모은다.
    - `Ut`(`com.back.standard.util`) : 이 프로젝트의 업무(회원·글)와 상관없이 다른 프로젝트에서도 쓸 수 있는 유틸. `Ut.jwt` 처럼 소문자 중첩 클래스로 묶음을 나누고, 빈이 아닌 static 메서드라 어디서든 import 하나로 쓴다.
  - 해결 : JWT 를 만들 때마다 빌더 호출을 반복하지 않아도 된다. `AuthTokenService` 는 `Ut.jwt` 를, `Ut.jwt` 는 jjwt 를 쓰게 되어 라이브러리 사용 코드가 유틸 한곳에 모인다(65강). 039-1 테스트가 통과하고, 테스트가 출력한 두 JWT(t2, t3)의 내용은 모두 `{"name":"Paul","age":23,"iat":...,"exp":...}` 다.
  - 강사 저장소 : [066 커밋](https://github.com/jhs512/p-14181-2/commit/1c8cb374af11ac373588fdb2e139ecc8e115c832) `Ut.java`

### 040-1 액세스 토큰 생성 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bfe0bce74ba20ffbad6087fa3d551654b2f3559a)**
- **원인** : 액세스 토큰에는 "누구인지"를 알 수 있는 회원 정보가 들어 있어야, 요청을 받을 때 DB 를 조회하지 않고도 요청자를 알 수 있다(67강). 회원으로 액세스 토큰을 만드는 기능을 먼저 테스트로 적는다.
- **작업**
  - 추가 : `AuthTokenServiceTest.t4`("authTokenService.genAccessToken(member);") — user1 로 `authTokenService.genAccessToken(member)` 를 부르면 빈 문자열이 아닌 토큰을 돌려주는지 검사
  - 추가 : 테스트에 `MemberService` 주입
- **설명**
  - 역할
    - `AuthTokenServiceTest.t4` : user1 로 `authTokenService.genAccessToken(member)` 를 부르면 빈 문자열이 아닌 토큰이 나오는지 확인한다. user1 을 찾으려고 `MemberService` 를 주입한다.
  - 실패 이유 : `AuthTokenService.genAccessToken` 이 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다. 이 토큰이 생기면 글 작성 한 번에 SQL 이 두 번(회원 SELECT, 글 INSERT)에서 INSERT 한 번으로 줄 수 있다(67강).
  - 강사 저장소 : [068 커밋](https://github.com/jhs512/p-14181-2/commit/9e92364b8f4690a16dd0ebd776de1fbc37830d14) 일부 `AuthTokenServiceTest.java`

### 040-2 액세스 토큰 생성

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3966c2d06c61b38a0a80f871ff79a9d57f8a9277)**
- **원인** : 040-1 테스트가 `AuthTokenService.genAccessToken(member)` 를 요구한다.
- **작업**
  - 추가 : `AuthTokenService.genAccessToken(member)` — 회원의 `id`, `username` 을 내용으로 담아 `Ut.jwt.toString` 으로 JWT 를 만든다(시크릿 키 문자열, 만료 1년을 코드에 직접 적음)
- **설명**
  - 역할
    - `AuthTokenService.genAccessToken(member)` : 회원의 `id`, `username` 을 내용으로 담아 `Ut.jwt.toString` 으로 JWT 액세스 토큰을 만든다. 시크릿 키와 만료 시간(1년)은 아직 코드에 적혀 있다(044 에서 필드로, 045 에서 설정 파일로 옮긴다).
  - 해결 : 요청자를 알 수 있는 회원 정보가 담긴 액세스 토큰을 만들 수 있다. 액세스 토큰은 보통 사용자 인증 정보를 담은 토큰을 말하고 보통 JWT 로 만든다(68강). 040-1 테스트가 통과하고, 출력된 user1 토큰의 내용은 `{"username":"user1","id":3,"iat":...,"exp":...}` 다.
  - 강사 저장소 : [068 커밋](https://github.com/jhs512/p-14181-2/commit/9e92364b8f4690a16dd0ebd776de1fbc37830d14) `AuthTokenService.java`

### 041 JWT 검증·payload 추출 학습 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b9c9557b4d13de7c6a019a9ba29a5b688d860206)**
- **원인** : JWT 를 받는 쪽은 서명이 맞는지(위조·만료가 아닌지) 확인하고 내용(payload)을 꺼내야 한다. 유틸로 만들기 전에 jjwt 로 어떻게 하는지 학습 테스트로 익힌다(69강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t2` — 만든 JWT 를 `Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(jwt).getPayload()` 로 검증하며 읽고, 꺼낸 내용에 처음 넣은 `{name="Paul", age=23}` 이 모두 들어 있는지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t2` : 만든 JWT 를 `Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(jwt).getPayload()` 로 읽어, 처음 넣은 `{name="Paul", age=23}` 이 모두 들어 있는지 확인한다.
  - 해결 : 처음부터 통과해 jjwt 로 JWT 를 검증하고 내용을 꺼내는 법을 확인했다. `parseSignedClaims` 는 서명이 시크릿 키와 맞지 않거나 만료됐으면 예외를 던지고, 맞으면 내용(`Claims`)을 돌려주어 검증과 꺼내기가 한 번에 된다. 꺼낸 내용에는 넣은 값 외에 `iat`, `exp` 도 있어 `isEqualTo` 가 아니라 `containsAllEntriesOf` 로 비교한다.
  - 강사 저장소 : [069 커밋](https://github.com/jhs512/p-14181-2/commit/ea2fa353ababbd49707687e213cde3d3ad42228d) `AuthTokenServiceTest.java` (결정 사항 14)

### 042-1 JWT 유효성 검사 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dff564835ab0a214681f3ec6cf66679e04b28921)**
- **원인** : 041 에서 익힌 JWT 검증을 매번 파서 빌더로 쓰지 않도록, "이 시크릿 키로 서명된 유효한 JWT 인가"만 알려 주는 유틸 함수를 테스트로 먼저 적는다(70강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t3` — `Ut.jwt.toString` 으로 만든 JWT 를 `Ut.jwt.isValid(secret, jwt)` 가 `true` 로 판단하는지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t3` : `Ut.jwt.toString` 으로 만든 JWT 를 `Ut.jwt.isValid(secret, jwt)` 가 `true` 로 판단하는지 확인한다.
  - 실패 이유 : `Ut.jwt.isValid` 가 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다.
  - 강사 저장소 : [070 커밋](https://github.com/jhs512/p-14181-2/commit/15bab5819a0279ff199e45e4d6da8cce8d40c6fb) 일부 `AuthTokenServiceTest.java`

### 042-2 JWT 유효성 검사 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/06b2782b413a0952b0cac0fe2e59cb6a22f3f6ee)**
- **원인** : 042-1 테스트가 `Ut.jwt.isValid(secret, jwtStr)` 를 요구한다.
- **작업**
  - 추가 : `Ut.jwt.isValid(secret, jwtStr)` — 시크릿 키로 `parseSignedClaims` 를 시도해 예외가 없으면 `true`, 예외(서명 불일치, 만료, 형식 오류 등)가 나면 `false`
- **설명**
  - 역할
    - `Ut.jwt.isValid(secret, jwtStr)` : 시크릿 키로 `parseSignedClaims` 를 시도해 예외가 없으면 `true`, 서명 불일치·만료·형식 오류 등 어떤 예외든 나면 `false` 를 돌려준다. 부르는 쪽은 jjwt 의 예외 종류를 몰라도 된다.
  - 해결 : 파서 빌더를 매번 쓰지 않고 한 줄로 유효한 토큰인지 안다. 042-1 테스트가 통과한다. 검증에는 시크릿 키만 있으면 되고 DB 를 볼 필요가 없다. 위조지폐를 한국은행 DB 에서 일련번호로 조회(apiKey 방식)하지 않고, 지폐 자체를 살펴 진위를 가리는(액세스 토큰 방식) 것과 같다(63강).

    ```mermaid
    flowchart LR
      subgraph APIKEY["apiKey 방식"]
        A1["요청의 apiKey"] --> A2["DB 에서 회원 조회"]
      end
      subgraph TOKEN["액세스 토큰 방식"]
        T1["요청의 JWT"] --> T2["시크릿 키로 서명 검사"]
        T2 -->|"맞음"| T3["true"]
        T2 -->|"예외"| T4["false"]
      end
    ```
  - 강사 저장소 : [070 커밋](https://github.com/jhs512/p-14181-2/commit/15bab5819a0279ff199e45e4d6da8cce8d40c6fb) `Ut.java`

### 043-1 JWT payload 추출 유틸 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b3456ab32aa55af7ad46edc0726158a53fc3c56b)**
- **원인** : 유효한지 아는 것만으로는 부족하고, 토큰에 담긴 내용(누구인지)을 꺼내야 한다. JWT 에서 내용을 `Map` 으로 꺼내는 유틸 함수를 테스트로 먼저 적는다(71강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t3` — 넣은 내용을 변수 `payload` 로 두고, `Ut.jwt.payload(secret, jwt)` 로 꺼낸 `Map` 에 그 내용이 모두 들어 있는지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t3` : 넣은 내용을 변수 `payload` 로 두고, `Ut.jwt.payload(secret, jwt)` 로 꺼낸 `Map` 에 그 내용이 모두 들어 있는지 확인한다.
  - 실패 이유 : `Ut.jwt.payload` 가 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다.
  - 강사 저장소 : [071 커밋](https://github.com/jhs512/p-14181-2/commit/b23ed2c0d67d3f7af496b9ca1703ca7cdf4dd0ea) 일부 `AuthTokenServiceTest.java`

### 043-2 JWT payload 추출 유틸

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e61ccd80f0caabc56068e3aa9694f6cf46aa0e00)**
- **원인** : 043-1 테스트가 `Ut.jwt.payload(secret, jwtStr)` 를 요구한다.
- **작업**
  - 추가 : `Ut.jwt.payload(secret, jwtStr)` — 서명을 검증하며 내용을 읽어 `LinkedHashMap` 으로 돌려주고, 유효하지 않으면 `null`
- **설명**
  - 역할
    - `Ut.jwt.payload(secret, jwtStr)` : 서명을 검증하며 내용을 읽어 일반 `LinkedHashMap` 으로 돌려주고, 유효하지 않으면 `null` 을 돌려준다. jjwt 의 `Claims` 를 그대로 내보내지 않아 유틸을 쓰는 쪽이 jjwt 를 몰라도 된다.
  - 해결 : 유효한지뿐 아니라 토큰에 담긴 내용(누구인지)을 꺼낼 수 있다. `parseSignedClaims` 가 검증과 읽기를 함께 하므로 위조·만료된 토큰에서는 내용을 꺼낼 수 없고, 그때 예외 대신 `null` 이라 부르는 쪽이 "인증 정보 없음"으로 다루기 쉽다. 043-1 테스트가 통과한다.
  - 강사 저장소 : [071 커밋](https://github.com/jhs512/p-14181-2/commit/b23ed2c0d67d3f7af496b9ca1703ca7cdf4dd0ea) `Ut.java`

### 044-1 액세스 토큰 payload 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d07774dc62c425311dd14960f363c15f3676e7f8)**
- **원인** : 액세스 토큰을 받으면 "몇 번 회원, 어떤 username"인지를 꺼내야 한다. 시크릿 키는 `AuthTokenService` 안에서만 알면 되므로, 토큰만 주면 회원 정보를 돌려주는 메서드를 테스트로 먼저 적는다(72강).
- **작업**
  - 수정 : `AuthTokenServiceTest.t4` — user1 의 액세스 토큰을 `authTokenService.payload(accessToken)` 으로 풀면 `id`, `username` 이 user1 과 같은지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t4` : user1 의 액세스 토큰을 `authTokenService.payload(accessToken)` 으로 풀면 `id`, `username` 이 user1 과 같은지 확인한다. 시크릿 키는 `AuthTokenService` 안에서만 알면 되므로 토큰만 넘긴다.
  - 실패 이유 : `AuthTokenService.payload` 가 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다.
  - 강사 저장소 : [072 커밋](https://github.com/jhs512/p-14181-2/commit/32fda4710328865297e64fe1c80ee70c34ae988d) 일부 `AuthTokenServiceTest.java`

### 044-2 액세스 토큰 payload 추출

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c2232a04696f246aac3172745c4e39f2d0ac6386)**
- **원인** : 044-1 테스트가 `AuthTokenService.payload(accessToken)` 을 요구한다.
- **작업**
  - 추가 : `AuthTokenService.payload(accessToken)` — `Ut.jwt.payload` 로 내용을 꺼내 `id`(int), `username`(String)만 담은 `Map` 을 돌려주고, 유효하지 않으면 `null`
  - 수정 : 시크릿 키와 만료 시간
    - 이전 : `genAccessToken` 안에 직접 적은 값
    - 이후 : 필드 `secret`, `expireSeconds` — 토큰을 만들 때와 읽을 때 같은 값을 써야 하므로 한곳에 둔다
- **설명**
  - 역할
    - `AuthTokenService.payload(accessToken)` : `Ut.jwt.payload` 로 내용을 꺼내 회원을 알아보는 데 필요한 `id`(int), `username`(String)만 담은 `Map` 을 돌려주고, 유효하지 않으면 `null`. `iat`, `exp` 등 다른 값은 버린다.
    - 필드 `secret`, `expireSeconds` : 토큰을 만들 때(`genAccessToken`)와 읽을 때(`payload`) 같은 값을 쓰도록 한곳에 둔다.
  - 해결 : 액세스 토큰만 주면 몇 번 회원, 어떤 username 인지 알 수 있다. 044-1 테스트가 통과한다. `genAccessToken` 은 `long id` 를 넣지만 JSON 으로 풀 때 작은 숫자는 `Integer` 로 읽혀서 `(int)` 로 바꿀 수 있다.
  - 강사 저장소 : [072 커밋](https://github.com/jhs512/p-14181-2/commit/32fda4710328865297e64fe1c80ee70c34ae988d) `AuthTokenService.java`

### 045 JWT 시크릿 키와 만료 시간을 설정 파일로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a727ff126f8917501a29f8a6fa216606c2c14397)**
- **원인** : JWT 시크릿 키와 액세스 토큰 만료 시간이 코드(서비스와 테스트 두 곳)에 직접 적혀 있다. 환경마다 바꾸기 어렵고 두 곳이 어긋날 수 있다(73강).
- **작업**
  - 추가 : `application.yaml` 에 `custom.jwt.secretKey`, `custom.accessToken.expirationSeconds: "#{60*20}"`
  - 수정 : `AuthTokenService`, `AuthTokenServiceTest` 의 `secret`, `expireSeconds`
    - 이전 : 코드에 적은 문자열과 1년(초)
    - 이후 : `@Value("${custom.jwt.secretKey}")`, `@Value("${custom.accessToken.expirationSeconds}")`
- **설명**
  - 역할
    - `application.yaml` 의 `custom.jwt.secretKey`, `custom.accessToken.expirationSeconds` : JWT 시크릿 키와 액세스 토큰 만료 시간을 설정 한곳에 둔다. 만료 시간 `#{60*20}` 은 SpEL 계산식으로 20분이다.
    - `@Value` 필드 `secret`, `expireSeconds` : `AuthTokenService` 와 `AuthTokenServiceTest` 가 같은 설정 값을 읽는다.
  - 해결 : 환경마다 설정만 바꾸면 되고, 서비스가 만든 토큰을 테스트가 같은 키로 검증하므로 두 곳이 어긋나지 않는다. 테스트의 기대값을 바꾸지 않았고 모두 통과하며, 출력된 user1 토큰은 헤더 `{"alg":"HS512"}`, 내용 `{"username":"user1","id":3,...}`, `exp - iat = 1200` 초다. 액세스 토큰은 폐기할 수 없으므로(JWT 특성) 짧게 쓰고, 만료되면 apiKey(리프레시 토큰)로 다시 받는다(60강). 이 시크릿 키는 강의용 예시 값이라, 실제 서비스라면 공개 저장소에 두지 않고 환경 변수 등으로 넣어야 한다.
  - 강사 저장소 : [073 커밋](https://github.com/jhs512/p-14181-2/commit/531d87ef1e39eca50279ff9a300a85c4926e1e97) `application.yaml`, `AuthTokenService.java`

### 046-1 로그인 액세스 토큰 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ab6fd34d16ee1fd90babcf7128c48b356f56873e)**
- **원인** : 액세스 토큰을 만드는 기능은 생겼지만 클라이언트가 받을 방법이 없다. 로그인하면 apiKey 와 함께 액세스 토큰도 응답 본문과 쿠키로 내려 주고, 로그아웃하면 두 쿠키를 모두 지우도록 테스트를 먼저 바꾼다(74강).
- **작업**
  - 수정 : 로그인 테스트(`t3`) — 응답의 `data.accessToken` 이 비어 있지 않고, `accessToken` 쿠키가 값이 있고 `path=/`·HttpOnly 인지 검사
  - 수정 : 로그아웃 테스트(`t9`) — `accessToken` 쿠키도 값 없음·`Max-Age=0`·`path=/`·HttpOnly 인지 검사
- **설명**
  - 역할
    - 로그인 테스트 `t3` : 응답의 `data.accessToken` 이 비어 있지 않고, `accessToken` 쿠키가 값이 있으며 `path=/`·HttpOnly(`accessTokenCookie.isHttpOnly()`)인지 확인한다.
    - 로그아웃 테스트 `t9` : `accessToken` 쿠키도 값 없음·`Max-Age=0`·`path=/`·HttpOnly 로 지워지는지 확인한다.
  - 실패 이유 : 로그인 응답에 토큰이 없어 `No value at JSON path "$.data.accessToken"`, 로그아웃 응답에 `accessToken` 쿠키가 없어 `NullPointerException: ... "accessTokenCookie" is null` 로 실패한다. apiKey 는 앞으로도 계속 쓰고, 짧게 쓰는 액세스 토큰이 만료되면 apiKey 로 다시 인증한다(74강).
  - 강사 저장소 : [074 커밋](https://github.com/jhs512/p-14181-2/commit/3be6cdf9f41ca2e2e3db0b7c7a684f6498871015) `ApiV1MemberControllerTest.java` (결정 사항 15)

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
  - 역할
    - `ApiV1MemberController.login` : 로그인한 회원의 액세스 토큰을 만들어 `accessToken` 쿠키와 응답 본문(`MemberLoginResBody` 의 `accessToken`)에 담는다.
    - `ApiV1MemberController.logout` : `apiKey` 와 함께 `accessToken` 쿠키도 지운다.
    - `MemberService.genAccessToken(member)` : 토큰 생성을 `AuthTokenService` 에 맡긴다. 다른 클래스는 이미 널리 쓰이는 `MemberService` 만 알면 되고, 구현은 `AuthTokenService` 에 남아 `MemberService` 가 너무 커지지 않는다(단일 책임, 75강 설명).
    - `AuthTokenService.genAccessToken`, `payload` : `public` 을 빼서 같은 패키지(`MemberService`, `AuthTokenServiceTest`)에서만 쓴다.
  - 해결 : 클라이언트가 로그인으로 액세스 토큰을 받고 로그아웃으로 지운다. 046-1 테스트가 통과한다. 실행하면 user2 로그인 → `Set-Cookie: apiKey=user2` 와 `Set-Cookie: accessToken=<JWT>`(둘 다 `Path=/; HttpOnly`), 본문에 `"accessToken":"<JWT>"`, 로그아웃 → 두 쿠키 모두 만료된다. 아직 인증(`Rq.getActor`)은 apiKey 만 쓰고, 047 에서 액세스 토큰을 먼저 쓰게 한다.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant MC as ApiV1MemberController
      participant MS as MemberService
      participant AT as AuthTokenService
      C->>MC: POST 로그인
      MC->>MS: genAccessToken(member)
      MS->>AT: genAccessToken(member)
      AT-->>MC: JWT
      MC-->>C: 쿠키 apiKey, accessToken 과 본문 apiKey, accessToken
    ```
  - 강사 저장소 : [074-2 커밋](https://github.com/jhs512/p-14181-2/commit/5237517d2e056f714ca6bd6a0d8b00766a0ea17d) `ApiV1MemberController.java`, `MemberService.java`, `AuthTokenService.java`

### 047-1 액세스 토큰 우선 인증 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d91dd3de6aac1adda4c1a3df3e3bed30058d2be6)**
- **원인** : 로그인으로 액세스 토큰을 받아도, 인증할 때는 여전히 apiKey 로 회원을 조회한다. 액세스 토큰이 있고 유효하면 그것을 먼저 쓰고, 없거나 유효하지 않으면 apiKey 로 인증하도록 테스트를 먼저 적는다(75강). apiKey 는 필수, 액세스 토큰은 선택이다.
- **작업**
  - 추가 : `ApiV1MemberControllerTest`
    - `t10` 헤더 `Authorization: Bearer wrong-api-key <user1 액세스 토큰>` → 200, user1 의 정보 (헤더에는 `Bearer apiKey accessToken` 순서로 공백으로 나눠 담는다)
    - `t11` 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` → 200, user1 의 정보
    - `t12` 헤더 `Authorization: Bearer user1 wrong-access-token` → 액세스 토큰이 유효하지 않으므로 apiKey 로 인증해 200, user1 의 정보
- **설명**
  - 역할
    - `t10` : 헤더 `Authorization: Bearer wrong-api-key <user1 액세스 토큰>`(`Bearer apiKey accessToken` 순서)으로 내 정보를 요청하면 user1 로 `200` 인지 확인한다.
    - `t11` : 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` 으로도 user1 로 `200` 인지 확인한다.
    - `t12` : 헤더 `Bearer user1 wrong-access-token` 이면 토큰이 유효하지 않아 apiKey 로 인증해 user1 로 `200` 인지 확인한다.
    - `t10`, `t11` 은 일부러 틀린 apiKey 를 함께 보내, 정말 액세스 토큰으로 인증됐는지 본다.
  - 실패 이유 : 지금 `Rq` 는 `Bearer ` 뒤 전체를 apiKey 로 보고(`"wrong-api-key <토큰>"`, `"user1 wrong-access-token"`) 쿠키에서도 apiKey 만 읽으므로, 세 테스트 모두 `401-3` 이 되어 `Status expected:<200> but was:<401>` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [075 커밋](https://github.com/jhs512/p-14181-2/commit/dbe32c2f61b6450106450bef6db48d0386d39f94)

### 047-2 액세스 토큰 우선 인증

- **[링크](https://github.com/bin0421/NewSBB-6/commit/89111ecabc20f254429edc267dd61893d5e1f061)**
- **원인** : 047-1 테스트가 액세스 토큰을 먼저 쓰고, 없거나 유효하지 않으면 apiKey 로 인증하라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()`
    - 이전 : 헤더 `Bearer ` 뒤 전체(또는 `apiKey` 쿠키)를 apiKey 로 보고 회원 조회
    - 이후 : 헤더를 공백으로 세 조각(`Bearer`, apiKey, accessToken)까지 나누고, 헤더가 없으면 `apiKey`·`accessToken` 쿠키를 읽는다. apiKey 가 비면 `401-1`. 액세스 토큰이 있고 `payload` 가 유효하면 그 `id` 로 회원을 찾고, 아니면 apiKey 로 찾는다(없으면 `401-3`)
  - 추가 : `MemberService.payload(accessToken)` — `AuthTokenService` 에 맡김, `MemberService.findById(id)`
- **설명**
  - 역할
    - `Rq.getActor()` : 헤더를 공백으로 `Bearer`, apiKey, accessToken 세 조각까지 나누고, 헤더가 없으면 `apiKey`·`accessToken` 쿠키를 읽는다. apiKey 가 비면 `401-1`. 액세스 토큰의 `payload` 가 유효하면 그 `id` 로, 아니면 apiKey 로 회원을 찾고 없으면 `401-3`.
    - `MemberService.payload(accessToken)` : 토큰 해석을 `AuthTokenService` 에 맡긴다.
    - `MemberService.findById(id)` : 토큰의 `id` 로 회원을 찾는다.
  - 해결 : 액세스 토큰이 있고 유효하면 그것을 먼저 쓰고, 만료·위조로 `payload` 가 `null` 이면 자연스럽게 apiKey 인증으로 넘어간다(apiKey 필수, 액세스 토큰 선택). 047-1 을 포함한 테스트 40개가 모두 통과한다. 실행 확인(user2 로그인으로 받은 토큰 `<AT>`, 내 정보) : `Bearer user2` → `200`, `Bearer wrong-api-key <AT>` → `200` 유저2, `Bearer user2 wrong-access-token` → `200` 유저2, `Bearer wrong-api-key wrong-access-token` → `401-3`, 쿠키 `apiKey=wrong; accessToken=<AT>` → `200` 유저2. 다만 아직 토큰의 `id` 로 `findById` 를 해 DB 조회가 남아 있다(참조 주석 "임시코드", 049-1 에서 없앤다).

    ```mermaid
    flowchart TD
      A["헤더 또는 쿠키에서 apiKey, accessToken"] --> B["apiKey 비었나"]
      B -->|"비었음"| X1["401-1"]
      B -->|"있음"| C["accessToken payload 유효한가"]
      C -->|"유효"| D["토큰의 id 로 findById"]
      C -->|"없음 또는 무효"| E["apiKey 로 회원 조회"]
      E -->|"없음"| X3["401-3"]
      E -->|"있음"| F["actor"]
      D --> F
    ```
  - 강사 저장소 : [075 커밋](https://github.com/jhs512/p-14181-2/commit/dbe32c2f61b6450106450bef6db48d0386d39f94) `Rq.java`, `MemberService.java`

### 048 글 작성 액세스 토큰 인증 테스트

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4be5b6ef0710cb72b01821c03d114a8ef4a606a4)**
- **원인** : 047 에서 내 정보 API 로 확인한 "액세스 토큰 우선" 인증이 글 작성처럼 데이터를 바꾸는 API 에서도 똑같이 되는지 테스트로 확인해 둔다(81강).
- **작업**
  - 추가 : 글 작성 테스트 `t15`("글 쓰기, with wrong apiKey, with valid accessToken") — 헤더 `Bearer wrong-api-key <user1 액세스 토큰>` 으로 글 작성 → 201
  - 추가 : 글 작성 테스트 `t16`("글 쓰기, with wrong apiKey cookie, with valid accessToken cookie") — 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` 으로 글 작성 → 201
- **설명**
  - 역할
    - 글 테스트 `t15` : 헤더 `Bearer wrong-api-key <user1 액세스 토큰>` 으로 글을 쓰면 `201` 인지 확인한다.
    - 글 테스트 `t16` : 쿠키 `apiKey=wrong-api-key`, `accessToken=<user1 액세스 토큰>` 으로 글을 쓰면 `201` 인지 확인한다.
    - 참조 이름은 `t14`, `t15` 인데 이 저장소에는 `t14`(Bearer 형식 아님)가 이미 있어 `t15`, `t16` 으로 붙였다.
  - 해결 : 047-2 의 액세스 토큰 우선 인증이 데이터를 바꾸는 글 작성에서도 똑같이 되어, apiKey 가 틀려도 액세스 토큰이 맞으면 성공함을 확인했다. 이미 되는 동작이라 처음부터 통과한다. 76\~80강 정리 : 액세스 토큰은 DB 없이 시크릿 키로 검증해 빠르지만 폐기할 수 없어 만료를 짧게 하고, 만료되면 apiKey(리프레시 토큰)로 다시 받는다.
  - 강사 저장소 : [081 커밋](https://github.com/jhs512/p-14181-2/commit/6046c3e82fdcdab4bccabf7bcba4d6dd9ba023c1) `ApiV1PostControllerTest.java` (결정 사항 16)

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
  - 역할
    - `Member(int id, String username)` : 토큰에서 꺼낸 id·username 만으로 회원 객체를 만든다. JPA 가 관리하지 않는 객체라 이름·날짜가 없다. 글 작성자로 넣으면 id 만 외래 키로 저장되므로 저장 자체는 문제없다.
    - `BaseEntity.id`(`protected`) : 자식 생성자가 id 를 넣을 수 있게 연다.
    - `Rq.getActor()` : 액세스 토큰이 유효하면 `findById` 대신 `new Member(id, username)` 으로 요청자를 만든다. 토큰은 시크릿 키로 검증되므로 그 안의 id·username 은 믿을 수 있다(76강).
  - 실패 이유 : 토큰 인증이 DB 를 보지 않게 됐지만, 만든 회원 객체에 이름이 없어 047-1 의 `t10`, `t11` 이 `JSON path "$.data.name" expected:<유저1> but was:<null>` 로 실패한다. 실행 확인(`Bearer wrong-api-key <토큰>`, SQL 로그) : 내 정보 → `200` 이지만 `"msg":"null님의 정보입니다."`·이름·날짜 `null`, 글 작성 → `201`, `"authorId":4,"authorName":null`, 둘 다 member 조회 0번(apiKey 만 쓰면 이름 정상, 조회 1번). 참조에는 이 테스트가 없어 드러나지 않고, 강의는 85\~87강에서 다루므로 참조 순서대로 진행해 토큰에 이름을 넣는 051-3 에서 다시 통과한다. 83강(트랜잭션이 중첩되면 가장 바깥 트랜잭션만 작동, 영속성 컨텍스트는 트랜잭션과 함께 생기고 사라짐)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      subgraph BEFORE["이전 047-2"]
        A1["유효한 액세스 토큰"] --> A2["findById, member 조회 1번"]
        A2 --> A3["이름 있는 회원"]
      end
      subgraph AFTER["이후 049-1"]
        B1["유효한 액세스 토큰"] --> B2["new Member id, username"]
        B2 --> B3["이름 null 인 회원, 조회 0번"]
      end
    ```
  - 강사 저장소 : [084 커밋](https://github.com/jhs512/p-14181-2/commit/5f8290bdf8eaf8671e4f1a0a9d899d937ba67697) `Rq.java`, `Member.java`, `BaseEntity.java` (결정 사항 16)

### 049-2 회원 id 설정을 setId 로 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/29c5085423ef63c0ea68d113bdeb755219325729)**
- **원인** : 049-1 에서 `BaseEntity.id` 를 `protected` 로 열어 자식 클래스가 부모의 필드를 직접 건드린다. 부모의 필드는 부모가 관리하고, 자식은 정해진 메서드로만 바꾸게 하는 편이 낫다(84강).
- **작업**
  - 수정 : `BaseEntity.id`
    - 이전 : `protected int id`
    - 이후 : `private int id` + `@Setter(PROTECTED)` — 같은 패키지와 자식 클래스만 쓸 수 있는 `setId`
  - 수정 : `Member(int id, String username)` 에서 `this.id = id` → `setId(id)`
- **설명**
  - 역할
    - `BaseEntity.id` : 다시 `private` 이 되고, `@Setter(PROTECTED)` 로 같은 패키지와 자식 클래스만 쓸 수 있는 `setId` 를 둔다. 부모의 필드는 부모가 관리하고, `public` 이 아니라 아무 곳에서나 id 를 바꿀 수 없다.
    - `Member(int id, String username)` : 부모의 필드에 직접 넣지 않고 `setId(id)` 를 부른다.
  - 실패 이유 : 동작은 바뀌지 않는 리팩터링이라 049-1 과 같이 `t10`, `t11` 만 이름 `null` 로 실패하고(051-3 에서 통과) 나머지 테스트는 모두 통과한다.
  - 강사 저장소 : [084-2 커밋](https://github.com/jhs512/p-14181-2/commit/dd7c3770c63911399f14b7dca390ea82a94f9e78) `BaseEntity.java`, `Member.java` (결정 사항 16)

### 050-1 액세스 토큰 글 작성 작성자 이름 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e1b94ebb62736892a6df6791f82b52f26a265895)**
- **원인** : 049-1 부터 액세스 토큰으로 글을 쓰면 응답의 작성자 이름이 `null` 이다(토큰으로 만든 회원 객체에 이름이 없음). 응답에 작성자 이름이 제대로 나와야 한다는 것을 테스트로 적는다(85강).
- **작업**
  - 수정 : 액세스 토큰 글 작성 테스트(`t15`, `t16`) — 응답의 `authorId`, `authorName` 이 user1 의 id·이름인지 검사
- **설명**
  - 역할
    - 글 테스트 `t15`, `t16` : 액세스 토큰으로 글을 쓰면 응답의 `authorId`, `authorName` 이 user1 의 id·이름인지 확인한다.
  - 실패 이유 : 토큰으로 만든 회원 객체에 이름이 없어(049-1 부터) 두 테스트가 `JSON path "$.data.authorName" expected:<유저1> but was:<null>` 로 실패한다. 049-1 부터 실패 중인 내 정보 `t10`, `t11` 도 그대로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [085 커밋](https://github.com/jhs512/p-14181-2/commit/70d8d9c3130d4066c9cb43df1150ab1f2e430e38)

### 050-2 글 작성 때 작성자 회원 조회 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/0d9e177a093efc1bf8d87bd490a042327283af1b)**
- **원인** : 050-1 테스트가 액세스 토큰으로 글을 써도 응답에 작성자 이름을 요구한다.
- **작업**
  - 수정 : `ApiV1PostController.write` 의 작성자
    - 이전 : `rq.getActor()` (토큰으로 만든 회원 객체, 이름 없음)
    - 이후 : `memberService.findById(rq.getActor().getId()).get()` (DB 의 회원)
  - 추가 : 글 컨트롤러에 `MemberService` 주입
- **설명**
  - 역할
    - `ApiV1PostController.write` : 글의 작성자로 토큰으로 만든 회원 객체 대신, 그 id 로 DB 에서 조회한 회원을 쓴다. 그래서 응답에 작성자 이름이 들어간다.
    - `MemberService`(글 컨트롤러에 주입) : 작성자 회원 조회를 맡는다.
  - 실패 이유 : 050-1 테스트(`t15`, `t16`)는 통과하지만, 내 정보 API 는 아직 토큰으로 만든 회원 객체를 그대로 써서 `t10`, `t11` 이 이름 `null` 로 계속 실패한다(051-3 에서 통과). 실행 확인(user2 의 액세스 토큰, `Bearer wrong-api-key <토큰>`) : 글 작성은 `"authorName":"유저2"` 에 member 조회 1번, 내 정보는 아직 이름 `null` 에 조회 0번. 이름 하나 때문에 생긴 이 조회는 86강에서 이름을 토큰에 넣어 없앤다.
  - 강사 저장소 : [085 커밋](https://github.com/jhs512/p-14181-2/commit/70d8d9c3130d4066c9cb43df1150ab1f2e430e38) `ApiV1PostController.java` (결정 사항 16)

### 051-1 액세스 토큰 이름 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/578eca4fd6bc16bc0f4a24cfd46cc705183fe9ec)**
- **원인** : 이름은 응답마다 자주 쓰이는데 토큰에 없어서, 이름이 필요할 때마다 회원을 조회해야 한다. 클레임이 늘어나는 것이 좋지는 않지만(토큰이 커지고 쿠키는 모든 요청에 붙는다, 85강) 이름까지는 넣는 편이 가성비가 좋다(86강). 토큰에서 이름도 꺼낼 수 있어야 한다는 것을 먼저 테스트로 적는다.
- **작업**
  - 수정 : `AuthTokenServiceTest.t4` — `authTokenService.payload(accessToken)` 결과에 `id`, `username` 과 함께 `name` 도 들어 있는지 검사
- **설명**
  - 역할
    - `AuthTokenServiceTest.t4` : 액세스 토큰에서 꺼낸 내용(`authTokenService.payload`)에 `id`, `username` 과 함께 `name` 도 들어 있는지 확인한다. 클레임이 늘면 토큰이 커지지만(쿠키는 모든 요청에 붙는다), 응답마다 자주 쓰이는 이름까지는 넣는 편이 가성비가 좋다(85, 86강).
  - 실패 이유 : 토큰에 이름이 없어 `Expecting map: {"id"=3, "username"="user1"} to contain entries: ["name"="유저1", ...]` 로 실패한다. 049-1 부터 실패 중인 `t10`, `t11` 도 그대로 실패한다.
  - 강사 저장소 : [086 커밋](https://github.com/jhs512/p-14181-2/commit/6a35a1ae0c5c92d8cf357e851668dea39db421af) `AuthTokenServiceTest.java`

### 051-2 액세스 토큰에 이름 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/324be95e526c0dafe832b1d3bf6676d1e48ebe5e)**
- **원인** : 051-1 테스트가 액세스 토큰에 이름을 요구한다.
- **작업**
  - 수정 : `AuthTokenService.genAccessToken` — 내용에 `name` 추가
  - 수정 : `AuthTokenService.payload` — `id`, `username` 과 함께 `name` 도 돌려줌
- **설명**
  - 역할
    - `AuthTokenService.genAccessToken` : 액세스 토큰 내용에 `id`, `username` 과 함께 `name` 도 담는다.
    - `AuthTokenService.payload` : 토큰에서 `name` 도 꺼내 돌려준다.
  - 실패 이유 : 051-1 테스트는 통과한다(user1 의 토큰 내용 `{"username":"user1","id":3,"name":"유저1","iat":...,"exp":...}`). 하지만 `Rq` 는 아직 `new Member(id, username)` 로 회원 객체를 만들어 토큰의 이름을 버리므로 `t10`, `t11` 이 이름 `null` 로 실패한다(051-3 에서 통과).
  - 강사 저장소 : [086-2 커밋](https://github.com/jhs512/p-14181-2/commit/0e1d63fa0c04455c5c92cfc42b9bcab5b945d542) `AuthTokenService.java` (결정 사항 16)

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
  - 역할
    - `Member(id, username, name)` 생성자, `Member.setName` : 토큰의 이름을 회원 객체에 담는다(`nickname` 에 넣음).
    - `Rq.getActor()` : 토큰의 `id`, `username`, `name` 으로 DB 조회 없이 이름까지 있는 회원 객체를 만든다.
    - `ApiV1PostController.write` : 작성자로 다시 `rq.getActor()` 를 쓴다. 이름이 들어 있으니 회원 조회가 필요 없어 `MemberService` 주입도 빠졌다.
  - 해결 : 토큰으로 만든 회원 객체에 이름이 생겨, 049-1 부터 실패하던 `t10`, `t11`(액세스 토큰으로 내 정보)이 다시 통과하고 모든 테스트(42개)가 통과한다. 실행 확인(user2 의 액세스 토큰) : 글 작성은 `"authorName":"유저2"` 에 member 조회 0번(050-2 에서는 1번), 내 정보는 `"name":"유저2"` 이지만 날짜는 아직 `null` 에 조회 0번. 다만 86강의 말처럼, 쿼리 줄이기와 정보 표현(클라이언트와의 약속)이 부딪히면 정보 표현을 따른다. 쿼리가 늘어도 각 쿼리를 최적화하면 부담이 크지 않다.

    ```mermaid
    flowchart LR
      subgraph S1["050-2"]
        A1["토큰 id, username"] --> B1["Rq.getActor 이름 없음"]
        B1 --> C1["memberService.findById"]
        C1 --> D1["글 작성자 이름"]
      end
      subgraph S2["051-3"]
        A2["토큰 id, username, name"] --> B2["Rq.getActor 이름 있음"]
        B2 --> D2["글 작성자 이름"]
      end
    ```
  - 강사 저장소 : [086-3 커밋](https://github.com/jhs512/p-14181-2/commit/14281aa5ed9ad94396dddec0513d62ff490f383d) `Member.java`, `Rq.java`, `ApiV1PostController.java`

### 052-1 내 정보 최신성 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/b5a44bacf0b59ed39bfb270d206e273375fbb3a9)**
- **원인** : 내 정보 API 는 토큰으로 만든 회원 객체를 그대로 돌려준다. 그래서 날짜가 `null` 이고, 토큰을 받은 뒤에 바뀐 정보(예: 이름)는 반영되지 않는다. 내 정보처럼 최신 정보를 보여 줘야 하는 API 는 JWT 에 의존하면 안 된다는 것을 테스트로 적는다(87강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t13`("내 정보, 액세스 토큰 발급 뒤 바뀐 정보도 최신으로") — user1 의 액세스 토큰을 만든 뒤 이름을 "새이름"으로 바꾸고, 그 토큰으로 내 정보를 요청하면 생성일과 바뀐 이름 "새이름"이 나와야 한다
- **설명**
  - 역할
    - `ApiV1MemberControllerTest.t13` : user1 의 액세스 토큰을 만든 뒤 이름을 "새이름"으로 바꾸고, 그 토큰으로 내 정보를 요청하면 생성일과 바뀐 이름이 나오는지 확인한다. 내 정보처럼 최신 정보를 보여 줘야 하는 API 가 JWT 내용에 기대지 않는지 보는 테스트다(87강). 테스트가 `@Transactional` 이라 이름 변경이 같은 영속성 컨텍스트에 남아, 컨트롤러가 같은 회원을 조회하면 바뀐 이름을 얻는다.
  - 실패 이유 : 내 정보가 토큰으로 만든 회원 객체를 그대로 돌려줘 생성일이 `null` 이라 `JSON path "$.data.createDate" ... but: was null` 로 실패한다. 이름도 토큰에 담긴 "유저1"이다.
  - 강사 저장소 : 테스트 없음, 구현은 [087 커밋](https://github.com/jhs512/p-14181-2/commit/9f9c7b1eac3176b82aadbed1803dbbae7e60a704)

### 052-2 내 정보는 DB 에서 조회

- **[링크](https://github.com/bin0421/NewSBB-6/commit/cc2b032447794b9cb8965e54bed98326825f309f)**
- **원인** : 052-1 테스트가 내 정보에 DB 의 최신 정보를 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.me` 의 회원
    - 이전 : `rq.getActor()` (토큰으로 만든 회원 객체)
    - 이후 : `memberService.findById(rq.getActor().getId()).get()` (DB 의 회원)
- **설명**
  - 역할
    - `ApiV1MemberController.me` : 누구인지는 토큰으로 확인하고(`rq.getActor()`, DB 없이), 보여 줄 정보는 그 id 로 DB 에서 조회한 회원으로 만든다.
  - 해결 : 내 정보가 날짜와 바뀐 이름까지 최신으로 나와 052-1 테스트가 통과한다. 최신성이 중요한 곳만 조회하고, 글 작성처럼 id·이름이면 충분한 곳은 조회하지 않는다. 실행 확인(user2 의 액세스 토큰) : 내 정보는 날짜까지 채워지고 member 조회 1번, 글 작성은 조회 0번 그대로.

    ```mermaid
    flowchart LR
      A["액세스 토큰"] --> B["Rq.getActor 인증, DB 조회 없음"]
      B -->|"글 작성"| C["토큰의 id·이름 그대로 사용"]
      B -->|"내 정보"| D["findById 로 DB 조회"]
      D --> E["최신 이름·날짜 응답"]
    ```
  - 강사 저장소 : [087 커밋](https://github.com/jhs512/p-14181-2/commit/9f9c7b1eac3176b82aadbed1803dbbae7e60a704) `ApiV1MemberController.java`

### 053-1 액세스 토큰 재발급 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4b401a2c77634b629c9daac4cf78987098482a67)**
- **원인** : 액세스 토큰은 만료가 짧다(20분). 지금은 만료되거나 틀린 토큰이 오면 apiKey 로 인증만 하고 끝나서, 클라이언트는 계속 만료된 토큰을 보낸다. 서버가 apiKey 로 새 액세스 토큰을 발급해 응답에 실어 주도록 테스트를 먼저 적는다(88강).
- **작업**
  - 추가 : `ApiV1MemberControllerTest.t14`("엑세스 토큰이 만료되었거나 유효하지 않다면 apiKey를 통해서 재발급") — `Bearer user1 wrong-access-token` 으로 내 정보를 요청하면 응답 헤더 `Authorization` 에 새 토큰이 있고, `accessToken` 쿠키(`path=/`, HttpOnly)도 같은 값으로 오는지 검사
- **설명**
  - 역할
    - `ApiV1MemberControllerTest.t14`(참조 이름 `t7`) : `Bearer user1 wrong-access-token` 으로 내 정보를 요청하면 응답 헤더 `Authorization` 에 새 토큰이 오고, 같은 값의 `accessToken` 쿠키(`path=/`, HttpOnly)도 오는지 확인한다. 프론트엔드가 401 을 받고 재발급 요청 후 다시 시도하는 방식은 모든 요청에 재시도 로직이 필요해 번거로워, 서버가 그 자리에서 재발급하는 방식을 정한다(88강).
  - 실패 이유 : 아직 재발급하지 않아 `Response header 'Authorization' Expected: not (null or a blank string) but: was null` 로 실패한다.
  - 강사 저장소 : [088 커밋](https://github.com/jhs512/p-14181-2/commit/a77a3ef7a88d23ff7464091bc8d900c2fbc04373) `ApiV1MemberControllerTest.java`

### 053-2 유효하지 않은 액세스 토큰 재발급

- **[링크](https://github.com/bin0421/NewSBB-6/commit/359120788f33870cba1fac758e012e0c2aeb3d1a)**
- **원인** : 053-1 테스트가 유효하지 않은 액세스 토큰이 오면 apiKey 로 인증한 뒤 새 토큰을 발급해 응답에 실으라고 요구한다.
- **작업**
  - 수정 : `Rq.getActor()` — 액세스 토큰이 있는데(`isAccessTokenExists`) 유효하지 않으면(`!isAccessTokenValid`) apiKey 로 찾은 회원으로 새 토큰을 만들어 `accessToken` 쿠키와 응답 헤더 `Authorization` 에 싣는다
  - 추가 : `Rq.setHeader(name, value)`
- **설명**
  - 역할
    - `Rq.getActor()` : 액세스 토큰이 있는데(`isAccessTokenExists`) 유효하지 않으면(`!isAccessTokenValid`) apiKey 로 찾은 회원으로 새 토큰을 만들어 `accessToken` 쿠키와 응답 헤더 `Authorization` 에 싣는다. 토큰이 아예 없으면(apiKey 만 보냄) 재발급하지 않아, 토큰을 쓰는 클라이언트에게만 새 토큰을 준다. 참조 088-2 의 `Rq` 와 똑같다.
    - `Rq.setHeader(name, value)` : 응답 헤더를 쓴다.
  - 해결 : 만료되거나 틀린 토큰을 보낸 요청도 apiKey 로 인증되어 실패하지 않고 새 토큰을 함께 받는다. 헤더 방식 클라이언트는 응답 헤더 `Authorization` 의 값으로 저장한 토큰을 바꾸고, 쿠키 방식(브라우저)은 `Set-Cookie` 로 자동으로 바뀐다. 053-1 테스트를 포함해 모든 테스트(44개)가 통과한다. 89강 실험(만료 10초)은 커밋하지 않고 실행 옵션 `--custom.accessToken.expirationSeconds=10` 으로 했다 : user2 로그인 직후 쿠키로 내 정보 → `200`, 재발급 없음 / 12초 뒤 → `200` 이면서 `Set-Cookie: accessToken=<JWT>; Path=/; HttpOnly` 와 `Authorization: <JWT>` 로 새 토큰 / 새 쿠키로 다시 → 재발급 없음.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant Rq
      participant DB
      C->>Rq: Bearer apiKey 만료된토큰
      Rq->>Rq: 토큰 검증 실패
      Rq->>DB: apiKey 로 회원 조회
      DB-->>Rq: 회원
      Rq-->>C: 200, Authorization 헤더와 accessToken 쿠키에 새 토큰
      C->>Rq: Bearer apiKey 새토큰
      Rq-->>C: 200, 재발급 없음
    ```
  - 강사 저장소 : [088-2 커밋](https://github.com/jhs512/p-14181-2/commit/3303baad85fc0f440e6a2879a28c9c7344f89b42) `Rq.java` (결정 사항 16)

### 054-1 관리자 회원 다건조회 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d1cba2521bac9a01f568f9f3847a05483f04147f)**
- **원인** : 4부(스프링 시큐리티)를 시작하기 전에, 관리자만 써야 하는 API 를 하나 만든다. 먼저 관리자용 회원 다건조회(`GET /api/v1/adm/members`)를 테스트로 적는다(90강).
- **작업**
  - 추가 : `ApiV1AdmMemberControllerTest.t1`("다건조회") — 응답 배열의 길이가 전체 회원 수와 같고, 각 항목의 id·날짜·이름·username 이 회원과 같은지 검사
- **설명**
  - 역할
    - `ApiV1AdmMemberControllerTest.t1` : 관리자용 회원 다건조회(`GET /api/v1/adm/members`)의 응답 배열 길이가 전체 회원 수와 같고, 각 항목의 id·날짜·이름·username 이 회원과 같은지 확인한다. 관리자 API 는 응답을 `RsData` 로 감싸지 않고 목록을 바로 돌려주는 형식이다(참조와 같음). 4부(스프링 시큐리티)에서 막을 관리자 API 의 첫 예다(90강).
  - 실패 이유 : `ApiV1AdmMemberController` 와 `MemberService.findAll` 이 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다.
  - 강사 저장소 : [090-3 커밋](https://github.com/jhs512/p-14181-2/commit/949c56a027e9f43f70a7bf32968b8f34275c8c44) `ApiV1AdmMemberControllerTest.java` (결정 사항 6)

### 054-2 관리자 회원 다건조회 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/9ed89679605ef27f6e5d3fadca0d79aa96c57b5e)**
- **원인** : 054-1 테스트가 관리자용 회원 다건조회 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmMemberController`(`/api/v1/adm/members`) — `getItems()` 가 전체 회원을 `MemberDto` 목록으로 응답
  - 추가 : `MemberService.findAll()`
- **설명**
  - 역할
    - `ApiV1AdmMemberController.getItems()`(`/api/v1/adm/members`) : 전체 회원을 `MemberDto` 목록으로 응답한다.
    - `MemberService.findAll()` : 전체 회원을 읽는다.
  - 실패 이유 : `MemberDto` 에는 username 이 없어 `No value at JSON path "$[0].username"` 으로 실패한다. 관리자는 회원 아이디까지 봐야 하므로 054-3 에서 username 을 담은 DTO 로 바꾼다. 또 아직 아무나 이 API 를 부를 수 있다. 스프링 시큐리티가 없다면 관리자 API 마다 "인증 → 관리자인지 확인" 코드를 직접 넣어야 한다(90강, 057 에서 다룬다).
  - 강사 저장소 : [090 커밋](https://github.com/jhs512/p-14181-2/commit/af4d807047c2dc526149fa237ca3dc5d53bad96c) `ApiV1AdmMemberController.java`, `MemberService.java` (결정 사항 16)

### 054-3 회원 응답에 username 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/dbc20486b1c99ed1f6bf9ae6a23c764e6c5c8d14)**
- **원인** : 관리자용 회원 목록에는 아이디(username)도 보여야 하는데, 일반 응답용 `MemberDto` 에는 없다.
- **작업**
  - 추가 : `MemberWithUsernameDto(id, createDate, modifyDate, username, name)`
  - 수정 : `ApiV1AdmMemberController.getItems` 의 응답
    - 이전 : `List<MemberDto>`
    - 이후 : `List<MemberWithUsernameDto>`
- **설명**
  - 역할
    - `MemberWithUsernameDto` : 관리자용 회원 응답. `MemberDto` 의 필드(id, 날짜, 이름)에 username 을 더한다.
    - `ApiV1AdmMemberController.getItems` : 회원 목록을 `MemberWithUsernameDto` 로 응답한다.
  - 해결 : 관리자 목록에 아이디가 나와 054-1 테스트가 통과한다. `MemberDto` 에 username 을 더하지 않았으므로 일반 사용자가 받는 응답(글 작성자 등)에는 다른 회원의 아이디가 드러나지 않는다(최소 공개 원칙, 8강). 실행 확인 : 인증 정보 없이 `GET /api/v1/adm/members` → `200`, 회원 다섯 명이 username 과 함께 나온다. 아직 아무나 볼 수 있다(057 에서 막는다).

    ```mermaid
    flowchart LR
      M["Member"] --> D1["MemberDto id, 날짜, name"]
      M --> D2["MemberWithUsernameDto id, 날짜, username, name"]
      D1 --> U1["일반 응답, 글 작성자 등"]
      D2 --> U2["관리자 회원 목록"]
    ```
  - 강사 저장소 : [090-2 커밋](https://github.com/jhs512/p-14181-2/commit/a24fd13a2ef92db11944fa42e6190d7a78d8e2d4) `MemberWithUsernameDto.java`, `ApiV1AdmMemberController.java`

### 055-1 내 정보 응답 형식 테스트 변경 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1142ec6f7f90865db0d9e0e31ddcd2b6f7fb43e6)**
- **원인** : 내 정보는 "누구인지"만 알려 주면 되는 단순한 조회인데 `RsData`(`resultCode`, `msg`, `data`)로 한 번 더 감싸고 있다. 응답을 회원 정보 그대로로 줄이고 username 도 넣는다(91강). 바뀐 형식을 먼저 테스트에 적는다.
- **작업**
  - 수정 : 내 정보 성공 테스트 6개(`t6`, `t8`, `t10`, `t11`, `t12`, `t13`)
    - 이전 : `$.resultCode`, `$.msg`, `$.data.id`, `$.data.name` …
    - 이후 : `$.id`, `$.createDate`, `$.username`, `$.name` … (`resultCode`, `msg` 검사 삭제)
- **설명**
  - 역할
    - 내 정보 성공 테스트 6개(`t6`, `t8`, `t10`, `t11`, `t12`, `t13`) : 응답이 `RsData` 로 감싸지지 않고 회원 정보 그대로(`$.id`, `$.createDate`, `$.username`, `$.name` …) 오는지 확인한다. 내 정보는 누구인지만 알려 주면 되는 단순 조회라 한 번 더 감쌀 필요가 없다(91강). 참조는 내 정보 테스트 두 개만 바꾸지만, 이 저장소에는 내 정보 테스트가 더 있어(047, 052) 모두 바꿨다.
    - 로그인하지 않은 경우 `t7`(401) : 오류 응답이라 `RsData` 형식 그대로 둔다.
  - 실패 이유 : 응답이 아직 `RsData` 로 감싸져 있어 6개 모두 `No value at JSON path "$.id"` 로 실패한다.
  - 강사 저장소 : [091 커밋](https://github.com/jhs512/p-14181-2/commit/a42420bfa4af1d6abdb27a1997e50931200b3f9e) `ApiV1MemberControllerTest.java`

### 055-2 내 정보 응답 형식 간소화

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4abe2eea945e190871ac72a8eedda6e1f6185480)**
- **원인** : 055-1 테스트가 내 정보를 `RsData` 없이 회원 정보 그대로(username 포함) 응답하라고 요구한다.
- **작업**
  - 수정 : `ApiV1MemberController.me` 의 응답
    - 이전 : `RsData<MemberDto>` — "○○님의 정보입니다."
    - 이후 : `MemberWithUsernameDto`
- **설명**
  - 역할
    - `ApiV1MemberController.me` : `RsData<MemberDto>`("○○님의 정보입니다.") 대신 `MemberWithUsernameDto` 를 바로 돌려준다.
    - `ResponseAspect`(그대로) : `RsData` 를 돌려주는 메서드에만 걸리므로, `resultCode` 가 없는 이 응답의 상태 코드는 기본값 200 이다.
  - 해결 : 응답이 회원 정보 그대로(username 포함)가 되어 055-1 테스트가 통과한다. 실행 확인 : `Bearer user2` → `200` / `{"id":4,"createDate":...,"modifyDate":...,"username":"user2","name":"유저2"}`, 인증 정보 없음 → `401-1`(오류는 그대로 `RsData`).
  - 강사 저장소 : [091-2 커밋](https://github.com/jhs512/p-14181-2/commit/e794e6d8571f3969d51d6eff2ff94923c4eb87c8) `ApiV1MemberController.java`

### 056-1 관리자 회원 단건조회 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e96bb208569f605726403a48cc894ef1a709841b)**
- **원인** : 관리자가 회원 한 명의 정보를 볼 API(`GET /api/v1/adm/members/{id}`)가 없다. 먼저 테스트로 적는다(92강).
- **작업**
  - 추가 : `ApiV1AdmMemberControllerTest.t2`("단건조회") — 1번 회원을 조회하면 id·날짜·username·이름이 그 회원과 같은지 검사
- **설명**
  - 역할
    - `ApiV1AdmMemberControllerTest.t2` : 관리자 회원 단건조회(`GET /api/v1/adm/members/{id}`)로 1번 회원을 조회하면 id·날짜·username·이름이 그 회원과 같은지 확인한다.
  - 실패 이유 : 처리할 메서드가 없어 `Handler type expected:<...ApiV1AdmMemberController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [092 커밋](https://github.com/jhs512/p-14181-2/commit/b18b48826db7987f032e79098a976d7c89ba8f6b) `ApiV1AdmMemberControllerTest.java`

### 056-2 관리자 회원 단건조회

- **[링크](https://github.com/bin0421/NewSBB-6/commit/74ca3f8d71465674627c252acd106591e34a0308)**
- **원인** : 056-1 테스트가 관리자용 회원 단건조회 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmMemberController.getItem(id)` — `GET /api/v1/adm/members/{id}`, `MemberWithUsernameDto` 로 응답
- **설명**
  - 역할
    - `ApiV1AdmMemberController.getItem(id)` : `GET /api/v1/adm/members/{id}` 로 회원 한 명을 `MemberWithUsernameDto` 로 응답한다. 없는 회원이면 `findById(id).get()` 의 `NoSuchElementException` 을 002 의 처리기가 `404-1` 로 바꾼다.
  - 해결 : 056-1 테스트가 통과한다. 실행 확인 : `/api/v1/adm/members/1` → `200` / `"username":"system","name":"시스템"`, `/99` → `404-1`. 아직 아무나 볼 수 있다(057 에서 막는다).
  - 강사 저장소 : [092-2 커밋](https://github.com/jhs512/p-14181-2/commit/ecf1c06f2fc955a00ddc9d106d7ff2b8681b1e8a) `ApiV1AdmMemberController.java`

### 057-1 관리자 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d0d5427ea271a68e94674cda2c155fb9e3be02a2)**
- **원인** : 관리자용 회원 API(목록·단건)를 아무나 부를 수 있다. 관리자 역할을 가진 회원만 쓸 수 있어야 한다는 것을 먼저 테스트로 적는다(93강).
- **작업**
  - 수정 : 다건조회·단건조회 테스트(`t1`, `t2`) — admin 의 apiKey 를 `Authorization` 헤더에 담아 요청
  - 추가 : `t3`("다건조회, without permission"), `t4`("단건조회, without permission") — user1 의 apiKey 로 요청하면 403, `403-1`, "권한이 없습니다."
- **설명**
  - 역할
    - `t1`, `t2`(다건·단건조회) : admin 의 apiKey 를 `Authorization` 헤더에 담아 요청하면 그대로 조회되는지 확인한다.
    - `t3`, `t4`(without permission) : user1 의 apiKey 로 요청하면 `403`, `403-1`, "권한이 없습니다." 인지 확인한다.
  - 실패 이유 : 아직 권한을 확인하지 않아 `t3`, `t4` 가 `Status expected:<403> but was:<200>` 으로 실패한다.
  - 강사 저장소 : [093 커밋](https://github.com/jhs512/p-14181-2/commit/a31d1fdd452b68b49e4b4543574597a7ca2544e0) `ApiV1AdmMemberControllerTest.java`

### 057-2 관리자만 관리자 회원 API 사용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/59c0a9bf04c76777357ba30a059fc37af77c038a)**
- **원인** : 057-1 테스트가 관리자 회원 API 를 관리자만 쓰게 하라고 요구한다.
- **작업**
  - 추가 : `Member.isAdmin()` — username 이 `system` 또는 `admin` 이면 관리자
  - 수정 : `ApiV1AdmMemberController.getItems`, `getItem` — `rq.getActor()` 로 인증한 뒤 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")`
- **설명**
  - 역할
    - `Member.isAdmin()` : username 이 `system` 또는 `admin` 이면 관리자로 본다. username 만 보므로 액세스 토큰으로 만든 회원 객체(id·username·이름만 있음)로도 바로 판단된다.
    - `ApiV1AdmMemberController.getItems`, `getItem` : 먼저 `rq.getActor()` 로 인증하고, 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")` 로 막는다.
  - 해결 : 관리자만 회원 API 를 쓰게 되어 057-1 테스트가 통과한다. 실행 확인 : `/api/v1/adm/members/1` 에 `Bearer admin` → `200`, `Bearer user1` → `403-1` "권한이 없습니다.", 인증 정보 없음 → `401-1`. 다만 관리자 API 를 늘릴 때마다 이 "인증 → 관리자 확인" 두 줄을 반복해야 한다. 스프링 시큐리티는 이런 주소 단위의 권한 체크를 컨트롤러에 들어오기 전 한곳에서 하게 해 준다(90강). 글 수정 때 작성자 확인처럼 데이터마다 다른 권한 체크는 시큐리티가 말하는 인가가 아니다.

    ```mermaid
    flowchart LR
      A["요청"] --> B["rq.getActor 인증"]
      B -->|"인증 정보 없음"| X["401-1"]
      B -->|"인증됨"| C["isAdmin 확인"]
      C -->|"관리자 아님"| Y["403-1 권한이 없습니다."]
      C -->|"관리자"| D["회원 조회, 200"]
    ```
  - 강사 저장소 : [093-2 커밋](https://github.com/jhs512/p-14181-2/commit/56163fb4504da7d49d2ef350e6cd8a38cacad0e7) `Member.java`, `ApiV1AdmMemberController.java`

### 058-1 관리자 글 개수 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/776afe509bc41565d1139ccaee51894c74ec3564)**
- **원인** : 관리자가 볼 글 통계 API(`GET /api/v1/adm/posts/count`, 전체 글 개수)가 필요하다. 먼저 테스트로 적는다(94강).
- **작업**
  - 추가 : 빈 `ApiV1AdmPostController`(`/api/v1/adm/posts`)
  - 추가 : `ApiV1AdmPostControllerTest.t1`("count") — 응답의 `all` 이 전체 글 수와 같은지 검사
- **설명**
  - 역할
    - `ApiV1AdmPostControllerTest.t1` : 관리자 글 통계(`GET /api/v1/adm/posts/count`) 응답의 `all` 이 전체 글 수와 같은지 확인한다.
    - 빈 `ApiV1AdmPostController`(`/api/v1/adm/posts`) : 테스트가 이 컨트롤러 클래스를 쓰므로 컴파일되도록 미리 둔다.
  - 실패 이유 : 처리할 메서드가 없어 `Handler type expected:<...ApiV1AdmPostController> but was:<...ResourceHttpRequestHandler>` 로 실패한다.
  - 강사 저장소 : [094 커밋](https://github.com/jhs512/p-14181-2/commit/5d99dd3daf20bcc6c53aa213992505c2d83ce7f2) `ApiV1AdmPostController.java`, `ApiV1AdmPostControllerTest.java`

### 058-2 관리자 글 개수 API

- **[링크](https://github.com/bin0421/NewSBB-6/commit/24ee0c6e5c1bc7e896e2d4d80478bb1b2e6f0aee)**
- **원인** : 058-1 테스트가 관리자 글 개수 API 를 요구한다.
- **작업**
  - 추가 : `ApiV1AdmPostController.count()` — `GET /api/v1/adm/posts/count`, 응답 `AdmPostCountResBody(all)` 에 `postService.count()`
- **설명**
  - 역할
    - `ApiV1AdmPostController.count()` : `GET /api/v1/adm/posts/count` 에 `postService.count()` 를 `AdmPostCountResBody(all)` 로 응답한다.
  - 해결 : 058-1 테스트가 통과한다. 실행 확인 : 인증 정보 없이 요청해도 `200` / `{"all":3}`. 아직 아무나 볼 수 있다(058-3, 058-4 에서 막는다).
  - 강사 저장소 : [094-2 커밋](https://github.com/jhs512/p-14181-2/commit/e6961086879938997c9140b7812b050ecf2aa682) `ApiV1AdmPostController.java`

### 058-3 관리자 글 개수 권한 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/052b5eb4b2224035acdbc702b05e0189d7ef676f)**
- **원인** : 관리자 글 개수 API 도 관리자만 써야 한다. 먼저 테스트로 적는다(94강).
- **작업**
  - 수정 : 글 개수 테스트(`t1`) — admin 의 apiKey 를 `Authorization` 헤더에 담아 요청
  - 추가 : `t2`("count, without permission") — user1 의 apiKey 로 요청하면 403, `403-1`, "권한이 없습니다."
- **설명**
  - 역할
    - `t1` : admin 의 apiKey 를 `Authorization` 헤더에 담아 요청하면 글 개수가 나오는지 확인한다.
    - `t2`(count, without permission) : user1 의 apiKey 로 요청하면 `403`, `403-1`, "권한이 없습니다." 인지 확인한다. 참조에는 없는 테스트라, 이 테스트로 구현(058-4)과 나눴다.
  - 실패 이유 : 아직 권한을 확인하지 않아 `t2` 가 `Status expected:<403> but was:<200>` 으로 실패한다.
  - 강사 저장소 : [094-3 커밋](https://github.com/jhs512/p-14181-2/commit/1e17db66ababe7e2a88901ed65be81be2aa1c1e7) 일부 `ApiV1AdmPostControllerTest.java`

### 058-4 관리자 글 개수 권한 확인

- **[링크](https://github.com/bin0421/NewSBB-6/commit/de34c061d5513b139a95236fbc1ce43165647993)**
- **원인** : 058-3 테스트가 관리자 글 개수 API 를 관리자만 쓰게 하라고 요구한다.
- **작업**
  - 수정 : `ApiV1AdmPostController.count` — `rq.getActor()` 로 인증한 뒤 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")`
- **설명**
  - 역할
    - `ApiV1AdmPostController.count` : 먼저 `rq.getActor()` 로 인증하고, 관리자가 아니면 `ServiceException("403-1", "권한이 없습니다.")` 로 막는다.
  - 해결 : 058-3 테스트가 통과한다. 실행 확인 : `Bearer admin` → `200` / `{"all":3}`, `Bearer user1` → `403-1`. 이제 관리자 API 세 개(회원 목록·단건, 글 개수)에 같은 "인증 → 관리자 확인" 코드가 반복된다. 입구컷(접근 차단)을 앞에서 할수록 뒤의 코드가 간결해지므로(95강), 이 반복을 스프링 시큐리티로 옮기는 것이 4부의 목표다(99강 : 이 메서드의 인증·인가 세 줄이 사라진 미래 모습). 95강은 코드 변경이 없어 단계로 만들지 않았다.
  - 강사 저장소 : [094-3 커밋](https://github.com/jhs512/p-14181-2/commit/1e17db66ababe7e2a88901ed65be81be2aa1c1e7) 일부 `ApiV1AdmPostController.java`

### 059 스프링 시큐리티 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d10af8e6e4c41f8d0a9c6dde2d538af296b6dc43)**
- **원인** : 관리자 API 마다 반복되는 인증·인가 코드를 컨트롤러 앞에서 한 번에 처리하려고 스프링 시큐리티를 도입한다(96강). 먼저 의존성만 넣고 시큐리티가 기본으로 어떻게 동작하는지 본다.
- **작업**
  - 추가 : `build.gradle.kts` 에 `spring-boot-starter-security`, `spring-boot-starter-security-test`
- **설명**
  - 역할
    - `spring-boot-starter-security` : 들어오기만 해도 시큐리티 필터가 모든 요청 앞에 서서, 기본 설정대로 로그인한 사용자만 통과시킨다. 우리의 apiKey·JWT·쿠키 인증은 모르고, 자체 사용자(`user`)와 실행할 때마다 바뀌는 비밀번호로 Basic 인증을 요구한다(96, 99강).
    - `spring-boot-starter-security-test` : 테스트에서 시큐리티 관련 기능을 쓸 수 있게 한다.
  - 실패 이유 : 요청이 컨트롤러에 닿지 못해 컨트롤러 테스트 43개가 모두 `No handler` 로 실패한다(서비스 테스트 7개는 통과). 실행 확인 : `/api/v1/posts`, `/`, `/h2-console`, 로그인 API 모두 `401` + `WWW-Authenticate: Basic realm="Realm"`, 시작 로그에 `Using generated security password: <생성된 비밀번호>`. 강의가 일부러 보여 주는 실패라 (실패) 로 커밋한다.

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant S as 시큐리티 기본 설정
      participant Ctl as 컨트롤러
      C->>S: GET /api/v1/posts
      S-->>C: 401, WWW-Authenticate Basic
      Note over S,Ctl: 시큐리티 자체 사용자로 로그인해야만 컨트롤러로 감
    ```
  - 강사 저장소 : [096 커밋](https://github.com/jhs512/p-14181-2/commit/8e3ce0f3744b1503760d833e36450bca02c907d2) `build.gradle.kts` (결정 사항 16)

### 060 시큐리티 설정으로 모든 요청 허용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1811c5a1c03578e333be808631165d5d9208637e)**
- **원인** : 059 의 시큐리티 기본 설정은 모든 요청을 막는다. 우리 방식의 인증을 시큐리티에 연결하기 전까지는, 일단 모든 요청을 허용하고 REST API 에 맞지 않는 기본 기능을 끈다(97강).
- **작업**
  - 추가 : `SecurityConfig`(`com.back.global.security`)의 `SecurityFilterChain` 빈
    - `authorizeHttpRequests` : `/favicon.ico`, `/h2-console/**`, `/**` 모두 `permitAll()`
    - `headers.frameOptions(sameOrigin)` : H2 콘솔처럼 같은 사이트의 화면을 iframe 으로 띄울 수 있게
    - `csrf` 끔
- **설명**
  - 역할
    - `SecurityConfig` 의 `SecurityFilterChain` 빈 : 등록하면 시큐리티의 기본 설정(모두 로그인 필요, Basic 인증)을 대신한다.
    - `authorizeHttpRequests` : `/favicon.ico`, `/h2-console/**`, `/**` 를 모두 `permitAll()` 로 열어, 우리 인증을 시큐리티에 연결하기 전까지 요청을 그대로 컨트롤러에 넘긴다.
    - `headers.frameOptions(sameOrigin)` : 응답에 `X-Frame-Options: SAMEORIGIN` 을 붙여, H2 콘솔처럼 같은 사이트의 화면만 iframe 으로 띄울 수 있게 한다.
    - `csrf` 끔 : 켜 두면 CSRF 토큰 없는 POST 요청이 모두 거절된다. CSRF 는 브라우저가 쿠키를 자동으로 보내는 점을 노린 공격인데, 쿠키를 `SameSite=Lax`(최근 브라우저의 기본값)로 두고 상태를 바꾸는 요청을 POST·PUT·DELETE 로만 받고 CORS 로 허용할 출처를 엄격히 관리하면 REST API 는 따로 토큰을 쓰지 않아도 된다(98강).
  - 해결 : 059 에서 실패하던 테스트가 모두(50개) 통과한다. 실행 확인 : `GET /api/v1/posts/1` → `200`(응답 헤더 `X-Frame-Options: SAMEORIGIN`), `Bearer user1` 로 글 작성(POST) → `201`. `/h2-console` 은 `404` 인데 이 프로젝트 설정에서 H2 콘솔을 켜지 않았기 때문이다(시큐리티와 무관). 시작 로그에는 여전히 시큐리티의 임시 비밀번호가 찍히며, 자체 사용자를 쓰지 않게 하는 일은 뒤 강의에서 한다. 98\~103강(CSRF·SameSite, 필터와 인터셉터, 시큐리티는 컨트롤러 실행 전에 필터로 동작, `UsernamePasswordAuthenticationFilter` 앞에 우리 필터를 둬야 함, REST API + JWT 는 시큐리티에 맞춘 추가 작업이 필요함)은 코드 변경이 없어 단계로 만들지 않았다.

    ```mermaid
    flowchart LR
      subgraph S1["059 기본 설정"]
        A1["요청"] --> B1["시큐리티 필터"]
        B1 -->|"시큐리티 로그인 없음"| C1["401 Basic"]
      end
      subgraph S2["060 SecurityConfig"]
        A2["요청"] --> B2["시큐리티 필터, permitAll"]
        B2 --> C2["컨트롤러, 우리 방식 인증"]
      end
    ```
  - 강사 저장소 : [097 커밋](https://github.com/jhs512/p-14181-2/commit/454f745a19d7227127d6f2e5a0e9a9367f299c99) `SecurityConfig.java`

### 061-1 비밀번호 암호화 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/22a334afd51584b91bda6fd2f61c4854b43387b5)**
- **원인** : 비밀번호를 평문으로 저장하고 있다. 해킹당하면 원문이 그대로 털리고, 내부 직원도 볼 수 있으며, 법으로도 암호화가 정해져 있다(104강). 비밀번호를 복호화할 수 없는 방식으로 저장하고, 로그인할 때는 같은 방식으로 비교하도록 테스트를 먼저 적는다.
- **작업**
  - 추가 : `MemberServiceTest.t4`("비밀번호는 암호화해서 저장하고, 맞는 비밀번호인지 확인할 수 있다")
    - 가입한 회원의 저장된 비밀번호가 입력한 `1234` 와 다르다
    - `memberService.checkPassword(member, "1234")` 는 예외 없이 통과하고, 틀린 비밀번호면 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")`
- **설명**
  - 역할
    - `MemberServiceTest.t4` : 가입한 회원의 저장된 비밀번호가 입력한 `1234` 와 다른지(평문으로 저장하지 않는지), `memberService.checkPassword(member, "1234")` 는 예외 없이 통과하고 틀린 비밀번호면 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")` 인지 확인한다. 불일치 코드는 013 에서 정한 `401-2` 다(없는 아이디가 `401-1`).
  - 실패 이유 : `MemberService.checkPassword` 가 없어 테스트 컴파일이 `cannot find symbol` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [104 커밋](https://github.com/jhs512/p-14181-2/commit/64aa40a96faae6dcc4cc43a62525df975d44b5c6) (결정 사항 17)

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
  - 역할
    - `SecurityConfig.passwordEncoder()` : `BCryptPasswordEncoder` 를 빈으로 등록한다. BCrypt 는 되돌릴 수 없는(단방향) 해시이고, 같은 비밀번호도 매번 다른 무작위 값(솔트)을 섞어 다른 결과가 나온다.
    - `MemberService.join` : 저장하기 전에 비밀번호를 `passwordEncoder.encode` 한다. 샘플 회원도 `join` 으로 만들므로 함께 암호화된다.
    - `MemberService.checkPassword(member, password)` : `passwordEncoder.matches` 가 저장된 값에서 솔트를 꺼내 같은 방식으로 다시 계산해 비교하고, 다르면 `ServiceException("401-2", "비밀번호가 일치하지 않습니다.")` 를 던진다.
    - `ApiV1MemberController.login` : `equals` 대신 `checkPassword` 로 비밀번호를 확인한다. 해시는 매번 달라 `equals` 로는 비교할 수 없다.
  - 해결 : 비밀번호가 DB 에 `$2a$10$...`(BCrypt, 60자)로 저장되면서도 로그인은 그대로 된다. 061-1 테스트와 기존 로그인 테스트(틀린 비밀번호 `401-2`)가 모두 통과한다. 실행 확인 : user1 / `1234` 로그인 → `200-1`, 틀린 비밀번호 → `401-2`.

    ```mermaid
    flowchart LR
      subgraph J["가입 join"]
        J1["1234"] --> J2["encode, 솔트 섞음"]
        J2 --> J3["DB 에 해시 저장"]
      end
      subgraph L["로그인 checkPassword"]
        L1["입력 비밀번호"] --> L2["matches, 저장된 솔트로 다시 계산"]
        L2 -->|"같음"| L3["200-1"]
        L2 -->|"다름"| L4["401-2"]
      end
    ```
  - 강사 저장소 : [104 커밋](https://github.com/jhs512/p-14181-2/commit/64aa40a96faae6dcc4cc43a62525df975d44b5c6) `SecurityConfig.java`, `MemberService.java`, `ApiV1MemberController.java` (결정 사항 17)

### 062-1 커스텀 인증 필터 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/3b46fee9ab4bb2b8be6a651ca9d79f4825f6719c)**
- **원인** : 시큐리티는 우리의 apiKey·JWT·쿠키 인증을 모른다. 시큐리티가 최종 인증 여부를 판단하기 전에, 우리 필터가 먼저 요청의 인증 정보를 읽어 시큐리티가 이해할 수 있는 형태로 바꿔 줘야 한다(102강). 그 필터의 뼈대를 만든다(105강).
- **작업**
  - 추가 : `CustomAuthenticationFilter`(`com.back.global.security`) — `OncePerRequestFilter` 를 상속한 `@Component`. 요청 주소를 `logger.debug` 로 남기고 다음 필터로 넘긴다(`filterChain.doFilter`)
- **설명**
  - 역할
    - `CustomAuthenticationFilter` : `OncePerRequestFilter` 를 상속해 한 요청에서 한 번만 실행되는 필터다. 컨트롤러보다 먼저, 요청이 서버에 들어오자마자 가로챌 수 있다(100강). 지금은 요청 주소를 `logger.debug` 로 남기고 `filterChain.doFilter` 로 다음 필터에 넘기기만 하는 뼈대이고, 뒤에서 여기에 우리 방식의 인증을 넣는다.
    - `@Component` : 스프링 부트가 이 필터를 서블릿 필터로 자동 등록해 모든 요청에서 실행한다. 아직 시큐리티 필터 체인 안의 정해진 자리에 있지는 않다(062-2).
  - 해결 : 시큐리티가 모르는 우리 인증(apiKey·JWT·쿠키)을 시큐리티가 판단하기 전에 끼워 넣을 자리가 생겼다(102강). 테스트를 바꾸지 않았고 모두 통과한다. 실행 확인 : 기본 로그 레벨(INFO)에서는 필터 로그가 0줄이고, 실행 옵션 `--logging.level.com.back=DEBUG` 로 띄우면 요청마다 `Processing request for /api/v1/posts/1` 같은 줄이 찍혀 필터가 실행됨을 확인했다(062-3 에서 설정 파일로 DEBUG 를 켠다).
  - 강사 저장소 : [105 커밋](https://github.com/jhs512/p-14181-2/commit/dafeb607cd3bd8f5feb7e102d880e95d2cfdf2f6), [105-3 커밋](https://github.com/jhs512/p-14181-2/commit/bd6737ab67b075bc59b049fb8d266b26d2d68fcf) `CustomAuthenticationFilter.java` (결정 사항 16)

### 062-2 커스텀 인증 필터를 시큐리티 필터 체인에 등록

- **[링크](https://github.com/bin0421/NewSBB-6/commit/a45b59858766278f05975041ded6efadda5dbfdf)**
- **원인** : 062-1 의 필터는 서블릿 필터로만 돌 뿐, 시큐리티 필터 체인 안에서 언제 실행되는지 정해져 있지 않다. 시큐리티가 인증 여부를 판단하기 전에(`UsernamePasswordAuthenticationFilter` 자리보다 앞) 실행돼야 한다(102, 105강).
- **작업**
  - 수정 : `SecurityConfig` — `CustomAuthenticationFilter` 를 주입받아 `addFilterBefore(customAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`
- **설명**
  - 역할
    - `SecurityConfig` 의 `addFilterBefore(customAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)` : 우리 필터를 시큐리티 필터 체인 안, `UsernamePasswordAuthenticationFilter` 의 순서 자리 앞에 둔다. 폼 로그인을 켜지 않아 그 필터 자체는 체인에 없지만, 그 필터의 순서 값을 기준으로 자리를 잡는다.
  - 해결 : 우리 필터가 인가를 맡는 `AuthorizationFilter` 보다 앞에서 실행되므로, 시큐리티가 판단하기 전에 인증 정보를 채울 수 있다. 테스트를 바꾸지 않았고 모두 통과한다. 실행 확인 : `--logging.level.org.springframework.security.web=DEBUG` 로 띄우면 `DisableEncodeUrlFilter` → `WebAsyncManagerIntegrationFilter` → `SecurityContextHolderFilter` → `HeaderWriterFilter` → `LogoutFilter` → `CustomAuthenticationFilter` → `RequestCacheAwareFilter` → `SecurityContextHolderAwareRequestFilter` → `AnonymousAuthenticationFilter` → `ExceptionTranslationFilter` → `AuthorizationFilter` 순서로 찍힌다(그림은 주요 필터만).

    ```mermaid
    flowchart LR
      A["SecurityContextHolderFilter"] --> B["HeaderWriterFilter"]
      B --> C["LogoutFilter"]
      C --> D["CustomAuthenticationFilter"]
      D --> E["RequestCacheAwareFilter"]
      E --> F["AnonymousAuthenticationFilter"]
      F --> G["ExceptionTranslationFilter"]
      G --> H["AuthorizationFilter"]
    ```
  - 강사 저장소 : [105-2 커밋](https://github.com/jhs512/p-14181-2/commit/c1dbedbd72ab4744593ebd986b36682d585da6c1) `SecurityConfig.java`

### 062-3 com.back 로그 레벨을 DEBUG 로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/401c8de634d9116e38ca8248f93c3c5da49ef194)**
- **원인** : 필터의 `logger.debug` 로그가 보이지 않는다. 스프링 부트의 기본 로그 레벨은 INFO 라 DEBUG 로그는 버려진다. 개발·테스트 중에는 우리 코드(`com.back`)의 로그를 DEBUG 까지 보는 편이 좋다(106강).
- **작업**
  - 추가 : `application.yaml` 의 `logging.level` 에 `com.back: DEBUG`
- **설명**
  - 역할
    - `application.yaml` 의 `logging.level` `com.back: DEBUG` : 우리 코드(`com.back`)의 로그를 DEBUG 까지 찍는다. 로그 레벨은 `TRACE < DEBUG < INFO < WARN < ERROR` 순이고 정한 레벨 이상만 찍히며, 스프링 부트의 기본은 INFO 다. 운영 환경에서는 보통 INFO 이상만 남긴다(106강).
  - 해결 : 필터의 `logger.debug` 로그가 보인다. 실행 확인 : 요청마다 `DEBUG c.b.g.s.CustomAuthenticationFilter : Processing request for /api/v1/posts/1` 같은 줄이 찍힌다. 테스트를 바꾸지 않았고 모두 통과한다. 107강 필터 실험은 커밋하지 않고, 참조의 필터 코드로 잠깐 바꿔 실행한 뒤 되돌렸다.
    - 실험 1 : `/api/` 로 시작하면 필터가 직접 404 응답을 쓰고 끝낸다 → `GET /api/v1/posts/1` 은 컨트롤러에 가지 않고 `404` / `{"resultCode": "404-1", "msg": "메롱"}`, `GET /` 은 그대로 `200`. 필터가 컨트롤러 앞에서 요청을 막을 수 있다.
    - 실험 2 : `filterChain.doFilter(...)` 를 지운다 → 모든 요청이 `200` 이지만 본문이 0바이트. 다음 필터·컨트롤러로 넘기지 않으면 아무 일도 일어나지 않는다.
  - 강사 저장소 : [105-4 커밋](https://github.com/jhs512/p-14181-2/commit/35b0b0971a8c260e8ed58f64698ed19910f722c5) `application.yaml` (결정 사항 16)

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
  - 역할
    - `CustomAuthenticationFilter` : `/api/` 로 시작하지 않는 요청과 `/api/v1/members/login`, `/api/v1/members/logout`, `/api/v1/members/join` 은 그대로 통과시키고, 그 밖에는 `Rq.getActor()` 와 같은 방식으로 `Authorization` 헤더(`Bearer apiKey accessToken`) 또는 쿠키에서 apiKey·accessToken 을 읽어 DEBUG 로그로 남긴다. Bearer 형식이 아니면 `ServiceException("401-2", ...)` 를 던진다. 읽기 위해 `Rq` 를 주입받는다. 참조의 가입 주소 `/api/v1/members/join` 은 실제 가입 주소(`POST /api/v1/members`)와 다르지만(참조와 같음), 가입 요청에는 보통 인증 정보가 없어 지금은 문제가 되지 않는다.
    - `Rq.getHeader`, `Rq.getCookieValue` : 필터가 쓸 수 있게 `public` 이 됐다.
  - 실패 이유 : 빈 순환 참조로 애플리케이션이 시작되지 않는다. 필터는 `Rq` 가, `Rq` 는 `MemberService` 가, `MemberService` 는 `PasswordEncoder` 가 필요한데, `PasswordEncoder` 빈은 `SecurityConfig` 에 있고 `SecurityConfig` 는 다시 필터가 필요하다. 스프링은 기본으로 순환 참조를 허용하지 않아 테스트 51개가 모두 `Failed to load ApplicationContext` 로 실패하고, 실행하면 `APPLICATION FAILED TO START` 와 함께 순환 참조가 찍힌다. 강의(109강)가 해설하는 실패라 (실패) 로 커밋한다.

    ```mermaid
    flowchart LR
      F["customAuthenticationFilter"] --> R["rq"]
      R --> M["memberService"]
      M -->|"PasswordEncoder"| S["securityConfig"]
      S -->|"필터 주입"| F
    ```
  - 강사 저장소 : [108 커밋](https://github.com/jhs512/p-14181-2/commit/362dc9bf287de755cab517700b16f6093a8eb8fd) `CustomAuthenticationFilter.java`, `Rq.java` (결정 사항 16, 18)

### 063-2 순환 참조 해결 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/1a8b1e9be10a419da0dc6aeba5a51d1c266243ff)**
- **원인** : 063-1 의 빈 순환 참조(`customAuthenticationFilter` → `rq` → `memberService` → `securityConfig` → `customAuthenticationFilter`)로 애플리케이션이 시작되지 않는다. 고리의 한 곳을 끊는다(108, 109강).
- **작업**
  - 수정 : `PasswordEncoder` 빈의 위치
    - 이전 : `SecurityConfig.passwordEncoder()`
    - 이후 : `AppConfig.passwordEncoder()`
- **설명**
  - 역할
    - `AppConfig.passwordEncoder()` : 이제 `PasswordEncoder` 빈을 여기서 만든다. `AppConfig` 는 필터에 기대지 않는다.
    - `SecurityConfig` : `PasswordEncoder` 빈이 빠져 필터 체인 설정만 맡는다. `MemberService` 가 더 이상 `SecurityConfig` 에 기대지 않는다.
  - 실패 이유 : 고리가 끊겨 애플리케이션은 다시 시작되고 51개 중 50개가 통과한다. 하지만 필터가 이제 `Authorization` 헤더가 Bearer 형식인지 직접 검사해 `ServiceException("401-2", ...)` 를 던지는데, 필터에서 난 예외는 컨트롤러 밖이라 `@RestControllerAdvice` 가 처리하지 못한다. 그래서 025-1 에서 넣은 글 `t14`(with not Bearer authorization header)가 401 응답 대신 `ServiceException: 401-2 : Authorization 헤더가 Bearer 형식이 아닙니다.` 예외로 실패한다. 참조에는 이 테스트가 없어 111강에서야 같은 문제가 드러나고 112강에서 고친다. 참조 순서대로 진행하고 066 에서 다시 통과한다. 실행 확인 : `Bearer user2 abc` 로 내 정보 → `200`, 필터 로그에 `apiKey : user2`, `accessToken : abc`. 로그인 요청은 필터가 바로 통과시켜 인증 정보 로그가 없다.

    ```mermaid
    flowchart LR
      F["customAuthenticationFilter"] --> R["rq"]
      R --> M["memberService"]
      M -->|"PasswordEncoder"| A["appConfig"]
      S["securityConfig"] -->|"필터 주입"| F
    ```

    ```mermaid
    sequenceDiagram
      participant C as 클라이언트
      participant F as CustomAuthenticationFilter
      participant H as 예외 처리기
      C->>F: Authorization 헤더가 Bearer 형식 아님
      F->>F: ServiceException 401-2 던짐
      Note over F,H: 컨트롤러 밖이라 처리기가 잡지 못함
      F-->>C: 401 JSON 대신 예외
    ```
  - 강사 저장소 : [108-2 커밋](https://github.com/jhs512/p-14181-2/commit/a0717fe13fc8a155d997e2eb968f9ffa1c998f90) `AppConfig.java`, `SecurityConfig.java` (결정 사항 16)

### 064 인증 정보 없는 요청은 필터 통과 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2b29269d9c570f7fc2dde3f537a244232dd08b4e)**
- **원인** : 필터는 모든 요청을 검사하지만, 로그인하지 않은 사람도 쓸 수 있는 요청(글 목록 보기 등)이 있다. 필터는 "누구인지 확인"만 하고, 인증 정보가 없다고 막지는 않는다. 막을지 말지는 시큐리티의 다른 설정이 정한다(110강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — apiKey 와 accessToken 이 둘 다 비어 있으면 바로 다음 필터로 넘긴다(`isApiKeyExists`, `isAccessTokenExists`)
- **설명**
  - 역할
    - `CustomAuthenticationFilter` : 모든 요청을 검사하지만 "누구인지 확인"만 한다. apiKey 와 accessToken 이 둘 다 비어 있으면 아무것도 하지 않고 다음 필터로 넘긴다. 막을지 말지는 시큐리티의 다른 설정이 정한다. 비유하면 신분증을 확인만 하는 경비원이고, 입장 여부는 다른 경비원이 정한다(110강).
  - 실패 이유 : 지금은 두 갈래 모두 `filterChain.doFilter` 로 끝나 동작은 이전과 같다(065 에서 인증 정보가 있을 때만 인증하는 코드가 뒤에 붙는다). 실패는 063-2 와 같은 이유다. 글 `t14`(Bearer 형식 아님)가 필터 예외로 실패하고(066 에서 통과), 나머지 50개는 통과한다.

    ```mermaid
    flowchart LR
      A["요청"] --> B["CustomAuthenticationFilter"]
      B -->|"apiKey·accessToken 둘 다 없음"| D["다음 필터로 바로 통과"]
      B -->|"인증 정보 있음"| C["인증 (065 에서 추가)"]
      C --> D
      D --> E["시큐리티 설정이 막을지 결정"]
    ```
  - 강사 저장소 : [110 커밋](https://github.com/jhs512/p-14181-2/commit/5d8571eea67a6b8ffb7179538523b1ff2a70f989) `CustomAuthenticationFilter.java`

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
  - 역할
    - `CustomAuthenticationFilter` : 인증 정보가 있으면 `Rq.getActor()` 와 같은 순서로 직접 인증한다. 유효한 액세스 토큰이면 `payload` 로, 아니면 apiKey 로 회원을 찾고, 토큰이 만료됐으면 새로 발급해 쿠키·응답 헤더에 싣는다. 없는 apiKey 면 `ServiceException("401-3")` 을 던진다.
    - `Rq.setHeader` : 필터가 재발급한 토큰을 응답 헤더에 쓸 수 있도록 `public` 이 됐다.
  - 실패 이유 : 필터는 컨트롤러 밖이라 필터가 던진 `ServiceException` 을 처리하는 곳이 없다. 없는 apiKey 테스트 `t11` 이 `ServiceException: 401-3 : API 키가 유효하지 않습니다.` 로 실패하고, 063-2 부터 실패 중인 `t14`(Bearer 형식 아님)도 그대로 실패한다. 나머지 49개는 통과한다. 지금은 `Rq.getActor()` 와 인증 코드가 중복되며, 인증을 필터에서 한 번만 하게 되면 `Rq` 쪽은 나중에 없앤다(111강, 073).

    ```mermaid
    sequenceDiagram
      participant 클라이언트
      participant 필터 as CustomAuthenticationFilter
      participant 어드바이스 as RestControllerAdvice
      클라이언트->>필터: Bearer wrong-api-key
      필터->>필터: apiKey 로 회원 찾기 실패, ServiceException 401-3
      Note over 필터,어드바이스: 컨트롤러 밖이라 어드바이스가 잡지 못함
      필터-->>클라이언트: 처리되지 않은 예외
    ```
  - 강사 저장소 : [111 커밋](https://github.com/jhs512/p-14181-2/commit/9e254356fca6c399efc488c52d6946ac6c6dc4b7) `CustomAuthenticationFilter.java` `Rq.java`

### 066 필터 인증 실패 응답 처리

- **[링크](https://github.com/bin0421/NewSBB-6/commit/194062ef71938a48c1ace253f6a56e4339891493)**
- **원인** : 필터에서 던진 `ServiceException` 은 컨트롤러 밖이라 `@RestControllerAdvice` 가 처리하지 못한다. 필터에서는 예외를 직접 잡아 응답을 써야 한다(112강).
- **작업**
  - 수정 : `CustomAuthenticationFilter.doFilterInternal` — 기존 로직을 `work(...)` 로 옮기고, `ServiceException` 을 잡아 `RsData` 의 상태 코드와 `resultCode`·`msg` 를 JSON 으로 직접 쓴다
  - 수정 : 없는 apiKey 테스트(`t11`), Bearer 형식 아님 테스트(`t14`) — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 역할
    - `CustomAuthenticationFilter.doFilterInternal` : 실제 인증은 `work(...)` 에 맡기고, 거기서 나온 `ServiceException` 을 잡아 `RsData` 의 상태 코드와 `resultCode`·`msg` 를 JSON 응답으로 직접 쓴다.
    - 없는 apiKey `t11`, Bearer 형식 아님 `t14` : 이제 필터에서 막혀 컨트롤러가 실행되지 않으므로 상태 코드·`resultCode`·`msg` 만 확인한다(컨트롤러·메서드 검사 삭제). 참조는 `t11` 만 바꾸지만 이 저장소에는 `t14` 도 있어 함께 바꿨다.
  - 해결 : apiKey 가 틀리거나 Bearer 형식이 아니면 컨트롤러에 들어가기 전에 필터가 우리 형식의 오류로 응답한다(입구컷). 063-2 부터 실패하던 `t14` 와 065 부터 실패하던 `t11` 이 통과해 모든 테스트(51개)가 통과한다. 인증 정보가 아예 없으면 필터는 통과시키고 컨트롤러의 `rq.getActor()` 가 `401-1` 로 응답한다(064). 실행 확인 (글 작성) : `Bearer wrong-api-key` → `401` / `401-3`, `Authorization: user2` → `401` / `401-2`, 인증 정보 없음 → `401` / `401-1` "로그인 후 이용해주세요.", `Bearer user2` → `201`. 알려진 문제(참조와 같음) : Content-Type 을 `application/json`(charset 없음)으로 정해 실제 서버에서는 필터 응답의 한글이 `ISO-8859-1` 로 나가 깨진다. MockMvc 는 JSON 을 UTF-8 로 읽어 테스트는 통과한다(072-2 에서 해결).

    ```mermaid
    flowchart LR
      A["요청"] --> B["doFilterInternal"]
      B --> C["work: 인증"]
      C -->|"성공 또는 인증 정보 없음"| D["다음 필터, 컨트롤러"]
      C -->|"ServiceException"| E["catch: RsData 로 401 JSON 직접 응답"]
    ```
  - 강사 저장소 : [112 커밋](https://github.com/jhs512/p-14181-2/commit/966113f3a46269f5181c48f76eb277793fb18ce7) `CustomAuthenticationFilter.java` `ApiV1PostControllerTest.java` (결정 사항 16)

### 067 인증 결과를 시큐리티 컨텍스트에 등록

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ac3193631b0ad5d56b0671300ff5107c4e1ba340)**
- **원인** : 필터가 우리 방식(apiKey·액세스 토큰)으로 인증에 성공해도 시큐리티는 그 사실을 모른다. 시큐리티는 `Member` 를 모르기 때문이다. 인증에 성공했으면 시큐리티가 이해하는 형태로 바꿔 직접 알려 줘야 한다(113, 114강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — 인증한 회원으로 시큐리티의 `User`(username, 빈 비밀번호, 권한 없음)를 만들고, 그것으로 `UsernamePasswordAuthenticationToken` 을 만들어 `SecurityContextHolder.getContext().setAuthentication(...)` 에 넣는다
- **설명**
  - 역할
    - `CustomAuthenticationFilter` : 우리 방식(apiKey·액세스 토큰)으로 인증한 회원을 시큐리티가 아는 `User` 로 바꿔 `SecurityContextHolder` 에 등록한다. 인증 자체는 계속 이 필터가 하고, 시큐리티에는 결과만 넘긴다.
    - `SecurityContext` : 이 요청을 보낸 사람이 누구인지 요청이 끝날 때까지 기억한다. 요청마다 따로 만들어지고 끝나면 비워진다.
  - 해결 : 이제 시큐리티의 뒤쪽 필터(인가)가 컨텍스트에 등록된 사용자를 보고 판단할 수 있다. 인증한 요청은 더 이상 익명 사용자로 처리되지 않는다(DEBUG 로그 `Set SecurityContextHolder to anonymous SecurityContext` 가 인증 정보 없는 요청에서만 찍힘). 아직 모든 요청을 허용하는 설정이라 응답은 그대로다.

    ```mermaid
    flowchart LR
      A["요청"] --> B["CustomAuthenticationFilter"]
      B -->|"apiKey·토큰 인증 성공"| C["SecurityContext 에 User 등록"]
      B -->|"인증 정보 없음"| D["익명 사용자"]
      C --> E["시큐리티 인가 필터"]
      D --> E
      E --> F["컨트롤러"]
    ```
  - 강사 저장소 : [114 커밋](https://github.com/jhs512/p-14181-2/commit/ca0e1027e553a25c042a3c10a7232944b43bde26) `CustomAuthenticationFilter.java`

### 068 시큐리티 사용자에 id·이름 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bcb2b78a307f17ffc266a3f1cfbd7af883f12deb)**
- **원인** : 시큐리티가 기본으로 쓰는 `User` 클래스에는 username·비밀번호·권한만 있고 회원 id·이름을 담을 곳이 없다(115강).
- **작업**
  - 추가 : `SecurityUser`(`com.back.global.security`) — 시큐리티의 `User` 를 상속하고 `id`, `name` 필드를 더한 클래스
  - 수정 : `CustomAuthenticationFilter` 가 시큐리티에 넘기는 사용자
    - 이전 : `new User(username, "", List.of())`
    - 이후 : `new SecurityUser(id, username, name, List.of())`
- **설명**
  - 역할
    - `SecurityUser` : 시큐리티의 `User` 를 상속해 회원 `id`·`name` 까지 담는 시큐리티용 사용자. 비밀번호 자리는 빈 문자열이다. 시큐리티가 인증하려고 쓰는 객체가 아니라, 우리가 이미 인증한 회원을 시큐리티가 이해하는 형태로 바꾼 것이다(JWT 방식에서 시큐리티는 인가만 맡는다, 116강).
    - `CustomAuthenticationFilter` : 시큐리티 컨텍스트에 `User` 대신 `SecurityUser` 를 넣는다.
  - 해결 : 시큐리티 컨텍스트에 username 뿐 아니라 회원 id·이름도 남아, 뒤에서 이 정보로 회원을 알아볼 수 있다(074 에서 `Rq` 가 사용). 응답은 바뀌지 않고 테스트도 모두 통과한다. 실행 확인은 067 과 같다(`Bearer user1` 요청은 익명으로 처리되지 않음).

    ```mermaid
    classDiagram
      class User {
        username
        password
        authorities
      }
      class SecurityUser {
        id
        name
      }
      User <|-- SecurityUser
    ```
  - 강사 저장소 : [115 커밋](https://github.com/jhs512/p-14181-2/commit/9ac4a286e6600bce94d280e87efd18d101323804) `SecurityUser.java` `CustomAuthenticationFilter.java`

### 069 관리자에게 ROLE_ADMIN 권한 부여

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6455658a0cb84c4ac613e0aa0bc6a8d5e47ddef9)**
- **원인** : 시큐리티가 "관리자만 이 주소에 들어올 수 있다"는 인가를 하려면, 요청자가 관리자인지를 권한(authority) 형태로 알아야 한다(118강).
- **작업**
  - 수정 : `CustomAuthenticationFilter` — `member.isAdmin()` 이면 `SimpleGrantedAuthority("ROLE_ADMIN")` 권한을, 아니면 빈 권한 목록을 `SecurityUser` 에 넣는다
- **설명**
  - 역할
    - `CustomAuthenticationFilter` : 관리자 회원이면 `SecurityUser` 에 `ROLE_ADMIN` 권한을, 아니면 빈 권한 목록을 담는다.
    - `ROLE_ADMIN` : 시큐리티에서 역할(role)은 `ROLE_` 로 시작하는 권한 이름이다. 설정의 `hasRole("ADMIN")` 은 이 권한이 있는지 확인한다(070-1).
  - 해결 : 시큐리티가 요청자가 관리자인지를 권한으로 알 수 있게 되어, 설정으로 관리자 인가를 할 준비가 됐다. 아직 이 권한을 쓰는 설정이 없어 응답은 바뀌지 않고 테스트도 모두 통과한다.
  - 강사 저장소 : [118 커밋](https://github.com/jhs512/p-14181-2/commit/e3e02891bc8bfc4ca1a4513fc45fccb9494e15f4) `CustomAuthenticationFilter.java`

### 070-1 관리자 API 인가를 시큐리티 설정으로 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/4e0df89947608c80f455bec1e0bd2a065a0bfad8)**
- **원인** : 관리자 API 마다 컨트롤러에서 "인증 → 관리자 확인"을 직접 하고 있다. 이 인가를 시큐리티 설정 한곳에서 선언적으로 처리한다(119강).
- **작업**
  - 수정 : `SecurityConfig` 의 `authorizeHttpRequests` 에 `.requestMatchers("/api/*/adm/**").hasRole("ADMIN")` 추가 (`/**` 의 `permitAll()` 보다 위)
- **설명**
  - 역할
    - `SecurityConfig.authorizeHttpRequests` 의 `/api/*/adm/**` 규칙 : 관리자 API 는 `ROLE_ADMIN` 권한이 있어야 들어온다. 규칙은 위에서부터 맞춰 보므로 `/**` 의 `permitAll()` 보다 위에 둔다(아래에 두면 적용되지 않는다). `*` 는 경로 한 칸(`v1` 등), `**` 는 그 뒤 여러 칸 전체다.
  - 실패 이유 : 관리자가 아니면 컨트롤러에 들어가기 전에 시큐리티가 막는다. 그래서 컨트롤러가 처리했는지 검사하는 권한 테스트 3개(관리자 회원 `t3`, `t4`, 관리자 글 개수 `t2`)가 `No handler` 로 실패한다. 실행 확인 : `Bearer admin` → `200`, `Bearer user1` 과 인증 정보 없음은 둘 다 `403` 인데, 본문이 우리 형식이 아닌 스프링 기본 오류 응답(`timestamp`, `status`, `error`, `path`)이다(070-3 에서 바꾼다).

    ```mermaid
    flowchart TD
      A["요청"] --> B{"관리자 주소 /api/*/adm 아래인가"}
      B -->|"예"| C{"ROLE_ADMIN 권한이 있나"}
      C -->|"있음"| D["컨트롤러"]
      C -->|"없음"| E["403 스프링 기본 오류 응답"]
      B -->|"아니오"| F["그 밖의 주소는 permitAll"]
      F --> D
    ```
  - 강사 저장소 : [119 커밋](https://github.com/jhs512/p-14181-2/commit/cdc0cb8631370436be8b1363187694fcf6f8d6e7) `SecurityConfig.java`

### 070-2 관리자 권한 테스트의 컨트롤러 검사 삭제 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/ca94ccdd5a1d4d32c164f0a75bb0a1b7b2ae46b1)**
- **원인** : 이제 관리자가 아닌 요청은 컨트롤러에 들어가지 못하고 입구에서 막힌다. 컨트롤러가 처리했는지 검사하는 줄은 더 이상 맞지 않는다(119강).
- **작업**
  - 수정 : 관리자 회원 권한 테스트(`t3`, `t4`), 관리자 글 개수 권한 테스트(`t2`) — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 역할
    - 관리자 회원 `t3`, `t4`, 관리자 글 개수 `t2` : 관리자가 아닌 요청이 막히는지를 상태 코드·`resultCode`·`msg` 로만 확인한다. 입구에서 막혀 컨트롤러가 실행되지 않으므로 컨트롤러·메서드 검사는 뺐다. 관리자 글 개수 `t2` 는 이 저장소에만 있는 테스트라 함께 바꿨다.
  - 실패 이유 : 시큐리티가 막을 때 응답 본문이 스프링 기본 오류 형식이라 세 테스트가 `No value at JSON path "$.resultCode"` 로 실패한다(070-3 에서 통과).
  - 강사 저장소 : [119-2 커밋](https://github.com/jhs512/p-14181-2/commit/b4036ee1d374745954fe2ccd61d5f80fc5e7c627) `ApiV1AdmMemberControllerTest.java` (결정 사항 18)

### 070-3 시큐리티 인증·인가 실패 응답 형식

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2d0086822a144c1ad2bc4aaa7c74852295ca852b)**
- **원인** : 시큐리티가 막을 때 스프링 기본 오류 형식(`timestamp`, `status`, `error`, `path`)으로 응답해, 우리 API 의 오류 형식(`resultCode`, `msg`)과 다르다. 인증·인가에 실패했을 때의 응답을 우리 방식에 맞춘다(119강).
- **작업**
  - 수정 : `SecurityConfig` 에 `exceptionHandling` 추가
    - `authenticationEntryPoint` : 인증되지 않은 사용자가 막히면 401 / `{"resultCode": "401-1", "msg": "로그인 후 이용해주세요."}`
    - `accessDeniedHandler` : 인증은 됐지만 권한이 없으면 403 / `{"resultCode": "403-1", "msg": "권한이 없습니다."}`
    - 둘 다 Content-Type `application/json;charset=UTF-8`
- **설명**
  - 역할
    - `authenticationEntryPoint` : 누구인지 모르는(익명) 요청이 막히면 401 / `401-1` "로그인 후 이용해주세요." 로 응답한다.
    - `accessDeniedHandler` : 누구인지는 알지만 권한이 없으면 403 / `403-1` "권한이 없습니다." 로 응답한다.
    - 둘 다 Content-Type 을 `application/json;charset=UTF-8` 로 정해 실제 서버에서도 한글이 깨지지 않는다(066 의 필터 응답은 charset 이 없어 깨진다).
  - 해결 : 시큐리티가 막아도 우리 API 의 오류 형식(`resultCode`, `msg`)으로 응답한다. 관리자 API 에 인증 정보 없이 오면 403 이 아니라 401 이 된다. 070-2 에서 실패하던 테스트 3개가 통과해 모든 테스트(51개)가 통과한다. 실행 확인 (관리자 회원 단건조회) : `Bearer user1` → `403` / `403-1`, 인증 정보 없음 → `401` / `401-1`, `Bearer admin` → `200`.

    ```mermaid
    flowchart LR
      A["시큐리티가 요청을 막음"] --> B{"인증된 사용자인가"}
      B -->|"아니오, 익명"| C["authenticationEntryPoint"]
      B -->|"예, 권한 없음"| D["accessDeniedHandler"]
      C --> E["401 / 401-1 로그인 후 이용해주세요."]
      D --> F["403 / 403-1 권한이 없습니다."]
    ```
  - 강사 저장소 : [119-3 커밋](https://github.com/jhs512/p-14181-2/commit/59ac4f2c2b1d18da5a559bb4b5f1feec45501449) `SecurityConfig.java`

### 070-4 관리자 API 의 수동 권한 체크 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/bf4193c1cc628012109ec23328fde3d1ce4a6fc9)**
- **원인** : 이제 시큐리티가 관리자 API 의 인가를 맡으므로, 컨트롤러 메서드마다 넣었던 "인증 → 관리자 확인" 코드는 필요 없다(119강).
- **작업**
  - 삭제 : `ApiV1AdmMemberController.getItems`, `getItem`, `ApiV1AdmPostController.count` 의 `rq.getActor()` + `isAdmin()` 확인 코드, 두 컨트롤러의 `Rq` 주입
- **설명**
  - 역할
    - `ApiV1AdmMemberController`, `ApiV1AdmPostController` : 이제 업무 코드만 남는다. 메서드마다 하던 "인증 → 관리자 확인"과 `Rq` 주입이 없어졌다.
    - `SecurityConfig` 의 `/api/*/adm/**` 규칙 : 관리자 API 의 접근 권한을 한 줄로 맡는다. 관리자 API 를 새로 만들어도 이 주소 아래에 두기만 하면 된다.
  - 해결 : 99강에서 본 "미래의 모습"이 됐다. 인가가 컨트롤러가 아니라 시큐리티 설정 한곳에 있다. 테스트를 바꾸지 않았고 모두 통과한다. 실행 확인 : 관리자 글 개수에 `Bearer admin` → `200` / `{"all":3}`, `Bearer user1` → `403-1`, 관리자 회원 목록에 인증 정보 없음 → `401-1`.

    ```mermaid
    flowchart LR
      subgraph 이전
        A1["요청"] --> B1["컨트롤러: rq.getActor, isAdmin 확인"] --> C1["업무 코드"]
      end
      subgraph 이후
        A2["요청"] --> B2["SecurityConfig: hasRole ADMIN"] --> C2["컨트롤러: 업무 코드만"]
      end
    ```
  - 강사 저장소 : [119-4 커밋](https://github.com/jhs512/p-14181-2/commit/0e4f076d8b3346c16f10cd5ddb2e832a653a52bd) `ApiV1AdmMemberController.java` `ApiV1AdmPostController.java`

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
  - 역할
    - `SecurityConfig.authorizeHttpRequests` : 주소별로 누가 들어올 수 있는지 정한다. 글·댓글 조회(GET), 로그인·로그아웃, 가입(POST)은 누구나, `/api/*/adm/**` 는 관리자만, 그 밖의 `/api/*/**` 는 로그인한 사용자만, API 가 아닌 주소는 누구나(`anyRequest().permitAll()`).
    - `{id:\d+}` 경로 변수 : 숫자일 때만 맞는다. `/api/v1/posts/write` 처럼 숫자가 아닌 주소는 이 규칙에 걸리지 않는다.
  - 실패 이유 : 로그인 없는 요청이 컨트롤러에 들어가지 못해, 컨트롤러가 처리했는지 검사하는 테스트 2개(글 작성 `t10` "without Authorization header", 내 정보 `t7` "로그인하지 않음")가 `No handler` 로 실패한다. 실행 확인 (인증 정보 없음) : 글 작성·내 정보 → 시큐리티가 `401` / `401-1`. 댓글 단건조회 `200`, 가입 `201`, 로그아웃 `200`, 홈(`/`) `200` 은 그대로 된다.

    ```mermaid
    flowchart TD
      A["요청"] --> B{"누구나 쓰는 API 인가: 글·댓글 조회, 로그인, 로그아웃, 가입"}
      B -->|"예"| P["통과"]
      B -->|"아니오"| C{"관리자 API 인가"}
      C -->|"예"| D["ROLE_ADMIN 필요"]
      C -->|"아니오"| E{"그 밖의 /api 주소인가"}
      E -->|"예"| F["로그인 필요, 아니면 401-1"]
      E -->|"아니오"| P
    ```
  - 강사 저장소 : [120 커밋](https://github.com/jhs512/p-14181-2/commit/3ea74db7e6790b07878293cc0652bc1c19e77fe9) `SecurityConfig.java`

### 071-2 로그인 없는 요청 테스트의 컨트롤러 검사 삭제

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6786086008570e79cbe57b3bf15c2b81d794cf03)**
- **원인** : 로그인하지 않은 요청은 이제 컨트롤러에 들어가지 못하고 시큐리티가 막는다. 컨트롤러가 처리했는지 검사하는 줄은 더 이상 맞지 않는다(120강).
- **작업**
  - 수정 : 글 작성 `t10`("without Authorization header"), 내 정보 `t7`("로그인하지 않음") — `handlerType`, `methodName` 검사 삭제
- **설명**
  - 역할
    - 글 작성 `t10`, 내 정보 `t7` : 로그인 없는 요청이 401 / `401-1` "로그인 후 이용해주세요." 를 받는지만 확인한다. 이제 컨트롤러의 `rq.getActor()` 대신 070-3 의 시큐리티 entry point 가 같은 응답을 만들므로 컨트롤러 검사는 뺐다. 내 정보 `t7` 은 이 저장소에만 있는 테스트라 함께 바꿨다.
  - 해결 : 071-1 에서 실패하던 두 테스트가 통과해 모든 테스트(51개)가 통과한다. 121강 실험(커밋하지 않음) : 참조처럼 글 상세보기(`GET /api/*/posts/{id}`)를 누구나 목록에서 잠깐 빼 보니, 인증 정보 없이 `GET /api/v1/posts/1` → `401` / `401-1`, `Bearer user1` → `200`, 글 목록은 그대로 `200` 이었다. 설정 한 줄로 컨트롤러를 건드리지 않고 로그인 필요 여부를 바꿀 수 있다. 참조도 바로 되돌리므로(121-2) 이 저장소도 되돌렸다.
  - 강사 저장소 : [120-2 커밋](https://github.com/jhs512/p-14181-2/commit/68f24052e1b6076fa4f5d130a660d60ea5adafac) `ApiV1PostControllerTest.java` (결정 사항 18)

### 072-1 갱신된 참조 반영 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e2d680cd59e521d5dfb95e25a2082c60f573ed10)**
- **원인** : 이 저장소가 063\~066 을 만든 뒤 강사 저장소의 108\~112 커밋이 다시 쓰였다. 갱신된 참조의 필터는 (1) 값 없이 `Authorization: Bearer` 만 오면 "Bearer 형식이 아님"이 아니라 "인증 정보 없음"으로 보고, (2) 필터가 직접 쓰는 실패 응답의 Content-Type 에 `charset=UTF-8` 을 붙여 한글이 깨지지 않게 한다. 이 두 동작을 먼저 테스트로 적는다. (결정 사항 18)
- **작업**
  - 추가 : 글 작성 테스트 `t17`("with empty Bearer authorization header") — `Authorization: Bearer` 로 글을 쓰면 401, `401-1`, "로그인 후 이용해주세요."
  - 수정 : 없는 apiKey 테스트(`t11`), Bearer 형식 아님 테스트(`t14`) — 응답 Content-Type 이 `application/json;charset=UTF-8` 인지 검사
- **설명**
  - 역할
    - 글 작성 `t17` : 값 없는 `Authorization: Bearer` 헤더를 "Bearer 형식 아님"이 아니라 "인증 정보 없음"(401 / `401-1`)으로 보는지 확인한다. 이런 헤더는 Swagger 의 Authorize 칸이나 Postman 의 토큰 변수가 비어 있을 때 흔히 온다. 형식이 틀린 것이 아니라 아직 로그인하지 않은 것이다.
    - 없는 apiKey `t11`, Bearer 형식 아님 `t14` : 필터 실패 응답의 Content-Type 이 `application/json;charset=UTF-8` 인지 확인한다. MockMvc 는 JSON 을 UTF-8 로 읽어 charset 이 없어도 한글 검사가 통과하므로 Content-Type 자체를 검사한다.
  - 실패 이유 : `t17` 은 필터가 `"Bearer"` 를 Bearer 형식이 아니라고 보고 `JSON path "$.resultCode" expected:<401-1> but was:<401-2>` 로, `t11`·`t14` 는 `Content type expected:<application/json;charset=UTF-8> but was:<application/json>` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [108 커밋](https://github.com/jhs512/p-14181-2/commit/362dc9bf287de755cab517700b16f6093a8eb8fd), [112 커밋](https://github.com/jhs512/p-14181-2/commit/966113f3a46269f5181c48f76eb277793fb18ce7) (결정 사항 18)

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
  - 역할
    - `CustomAuthenticationFilter` 의 헤더 해석 : 헤더가 정확히 `"Bearer"` 이면 `"Bearer "` 로 보고 apiKey·accessToken 을 모두 빈 값으로 만든다. 그래서 인증 정보 없는 요청으로 통과하고, 보호된 API 면 시큐리티의 entry point(070-3)가 `401-1` 로 응답한다.
    - `CustomAuthenticationFilter` 의 실패 응답 : Content-Type 에 `charset=UTF-8` 을 붙여 실제 서버에서도 한글이 깨지지 않는다.
  - 해결 : 갱신된 참조 108 커밋(`362dc9b`)·112 커밋(`966113f`)이 예전 커밋(`d7c8b83`, `227690f`)과 다른 부분만 반영해, 필터가 갱신된 참조의 112 커밋 시점과 같아졌다. 066 에 적은 한글 깨짐 문제가 해결된다. 072-1 테스트가 통과해 모든 테스트(52개)가 통과한다. 실행 확인 (글 작성) : `Bearer wrong-api-key` → `401` / `401-3` "API 키가 유효하지 않습니다."(한글 정상), `Authorization: Bearer` → `401` / `401-1` "로그인 후 이용해주세요.".

    ```mermaid
    flowchart LR
      A["Authorization 헤더"] --> B{"정확히 Bearer 인가"}
      B -->|"예"| C["뒤에 공백을 붙여 Bearer 공백으로 봄"]
      C --> D["apiKey·accessToken 빈 값"]
      D --> E["인증 정보 없음으로 통과"]
      E --> F["시큐리티 entry point 401-1"]
      B -->|"아니오"| G["기존대로 형식 검사·인증"]
    ```
  - 강사 저장소 : [108 커밋](https://github.com/jhs512/p-14181-2/commit/362dc9bf287de755cab517700b16f6093a8eb8fd), [112 커밋](https://github.com/jhs512/p-14181-2/commit/966113f3a46269f5181c48f76eb277793fb18ce7) `CustomAuthenticationFilter.java` (결정 사항 18)

### 073 Rq 의 자체 인증 제거

- **[링크](https://github.com/bin0421/NewSBB-6/commit/e119b15f33c52fde04fa16ae345f20990fb21fb6)**
- **원인** : 065 부터 필터가 요청마다 인증을 하는데, 컨트롤러가 부르는 `Rq.getActor()` 도 같은 인증을 한 번 더 한다. 인증은 요청마다 필터에서 한 번만 하면 된다(111, 122강).
- **작업**
  - 수정 : `Rq`
    - 이전 : `getActor()` 가 헤더·쿠키에서 apiKey·토큰을 읽어 직접 인증(약 50줄), `MemberService` 주입
    - 이후 : 필드 `actor` 와 `@Getter`·`@Setter` 만 둔다. `@RequestScope` 를 다시 붙인다
  - 수정 : `CustomAuthenticationFilter` — 인증한 회원을 `rq.setActor(member)` 로 넣는다
- **설명**
  - 역할
    - `Rq` : 더 이상 직접 인증하지 않고, 필터가 넣어 준 `actor` 를 들고 있다가 컨트롤러에 돌려준다. 요청마다 다른 값을 필드에 들고 있으므로 022 에서 뺐던 `@RequestScope` 가 다시 필요하다(35강). 싱글톤인 필터·컨트롤러에는 `Rq` 프록시가 주입되고, 프록시는 지금 요청의 `Rq` 로 연결된다.
    - `CustomAuthenticationFilter` : 인증한 회원을 `rq.setActor(member)` 로 `Rq` 에 넘긴다. 토큰 재발급 코드도 이제 필터에만 있다.
  - 해결 : 인증이 요청마다 필터에서 한 번만 일어난다(072-2 까지는 필터와 `Rq.getActor()` 둘 다 인증·재발급 코드를 가졌다). 로그인이 필요한 API 는 071 부터 시큐리티가 미리 막으므로 컨트롤러에서 `rq.getActor()` 가 `null` 일 일은 없다. 이 단계 뒤 `Rq`·필터·`SecurityConfig` 는 참조 122 시점과 같다. 테스트를 바꾸지 않았고 모두(52개) 통과한다. 실행 확인 : `Bearer user1` 내 정보 `200`, `Bearer user2` 글 작성 `201`, user1 의 글 삭제 `403-2`, 인증 정보 없이 글 작성 `401-1`, `Bearer user2 wrong-access-token` → `200` 과 함께 재발급 쿠키·`Authorization` 헤더가 한 번씩 온다.

    ```mermaid
    sequenceDiagram
      participant 필터 as CustomAuthenticationFilter
      participant Rq as Rq, 요청 스코프
      participant 컨트롤러
      필터->>필터: apiKey·토큰으로 인증, 필요하면 재발급
      필터->>Rq: setActor(member)
      컨트롤러->>Rq: getActor()
      Rq-->>컨트롤러: 필터가 넣은 member
    ```
  - 강사 저장소 : [122 커밋](https://github.com/jhs512/p-14181-2/commit/faf8b9272064dcc610987c796c6a1f2d1e3ee6f8) `Rq.java` `CustomAuthenticationFilter.java`

### 074 Rq 의 사용자를 시큐리티 컨텍스트에서 복원

- **[링크](https://github.com/bin0421/NewSBB-6/commit/095e170f56faa8e3b7c4aa017b18b6474428216b)**
- **원인** : 067 부터 필터는 인증한 사용자를 시큐리티 컨텍스트에 `SecurityUser` 로 넣는다. 073 에서는 같은 사용자를 `Rq` 의 필드에도 한 번 더 넣었다. 시큐리티 컨텍스트에 이미 있으니 `Rq` 는 거기서 꺼내 쓰면 된다(123강).
- **작업**
  - 수정 : `Rq`
    - 이전 : `@RequestScope`, 필드 `actor` 와 `@Getter`·`@Setter`
    - 이후 : `getActor()` 가 `SecurityContextHolder` 의 인증 정보에서 `SecurityUser` 를 꺼내 `new Member(id, username, name)` 으로 복원한다. 인증 정보가 없으면 `null`. `@RequestScope` 제거
  - 수정 : `CustomAuthenticationFilter` — `rq.setActor(member)` 삭제
- **설명**
  - 역할
    - `Rq.getActor()` : 시큐리티 컨텍스트의 인증 정보에서 `SecurityUser` 를 꺼내 `new Member(id, username, name)` 으로 복원한다. 인증 정보가 없으면 `null`. DB 를 조회하지 않으므로 복원한 `Member` 는 068 에서 넣은 id·username·이름만 가진다. 더 필요한 곳(글 작성자 확인, 내 정보)은 지금처럼 id 로 다시 조회한다.
    - `Rq` 의 `@RequestScope` 제거 : 요청별 값을 필드에 두지 않으므로 필요 없다(022, 35강과 같은 이유). 시큐리티 컨텍스트가 요청마다 따로 있어(124강) 싱글톤 `Rq` 가 꺼내도 지금 요청의 사용자가 나온다.
    - `CustomAuthenticationFilter` : `rq.setActor` 를 부르지 않는다. 인증 결과는 시큐리티 컨텍스트 한 곳에만 둔다.
  - 해결 : 같은 사용자를 두 군데(시큐리티 컨텍스트, `Rq`)에 넣던 중복이 없어졌다. 테스트를 바꾸지 않았고 모두(52개) 통과한다. 실행 확인은 073 과 같다(`200`, `201`, `403-2`, `401-1`, 잘못된 액세스 토큰이면 재발급 쿠키·헤더).

    ```mermaid
    flowchart LR
      A["CustomAuthenticationFilter"] -->|"SecurityUser 등록"| B["SecurityContext, 요청마다 따로"]
      B -->|"꺼내서 Member 로 복원"| C["Rq.getActor"]
      C --> D["컨트롤러"]
    ```
  - 강사 저장소 : [123 커밋](https://github.com/jhs512/p-14181-2/commit/5ae109f11155d6931c9b3cec68c190ea3ee9cd63) `Rq.java` `CustomAuthenticationFilter.java`

### 075 내 정보 Bearer 형식 아님 테스트 추가

- **[링크](https://github.com/bin0421/NewSBB-6/commit/40661eae23c2c18dd590e1510f667a1c3c62385f)**
- **원인** : 125강은 필터가 직접 쓰는 오류 응답을 잭슨으로 만들도록 바꾼다. 바꾸기 전에 필터의 오류 응답이 지금처럼 나오는지 지켜 줄 테스트를 먼저 둔다(125강).
- **작업**
  - 추가 : 회원 테스트 `t15`("Authorization 헤더가 Bearer 형식이 아닐 때 오류") — `Authorization: key` 로 내 정보를 요청하면 401, `401-2`, "Authorization 헤더가 Bearer 형식이 아닙니다."
- **설명**
  - 역할
    - 회원 테스트 `t15` : `Authorization: key` 로 내 정보를 요청하면 필터가 401 / `401-2` "Authorization 헤더가 Bearer 형식이 아닙니다." 로 응답하는지 확인한다. 글 작성 `t14` 와 같은 오류를 GET 요청, 그리고 로그인해야 하는 회원 API 에서 확인한다. 번호만 이 저장소에 맞게 `t15` 다.
  - 해결 : 076 에서 필터의 오류 응답을 만드는 방식을 바꾸기 전에, 응답이 그대로인지 지켜 줄 테스트가 생겼다. 이미 되는 동작이라 처음부터 통과하므로 81강(048)처럼 한 커밋으로 했다.
  - 강사 저장소 : [125 커밋](https://github.com/jhs512/p-14181-2/commit/b2328a2747d60db050466dd17a10340df184097f) `ApiV1MemberControllerTest.java`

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
  - 역할
    - `ObjectMapper` : 스프링부트 4(잭슨 3)의 `tools.jackson.databind.ObjectMapper` 빈. 필터에 주입되어 `RsData` 를 JSON 으로 바꾼다.
    - `CustomAuthenticationFilter` 의 실패 응답 : 문자열 틀에 값을 끼워 만들던 본문을 `objectMapper.writeValueAsString(rsData)` 로 만든다.
  - 해결 : 메시지에 `"` 같은 문자가 들어가도 JSON 이 깨지지 않는다. 본문이 컨트롤러가 돌려주는 `RsData` 와 같은 모양이 되어 `"data":null` 이 함께 오고 한 줄이 된다(`statusCode` 는 `@JsonIgnore` 라 빠진다). 테스트를 바꾸지 않았고 모두(53개) 통과한다. 실행 확인 : `Authorization: key` 로 내 정보 → `401` / `application/json;charset=UTF-8` / `{"resultCode":"401-2","msg":"Authorization 헤더가 Bearer 형식이 아닙니다.","data":null}`, 없는 apiKey `401-3` 도 같은 모양. 시큐리티의 401·403 응답은 아직 문자열 틀이고 076-2 에서 바꾼다.
  - 강사 저장소 : [125-2 커밋](https://github.com/jhs512/p-14181-2/commit/0080b1ffe18389c8ce3227cbe5bc08b579d01d79) `CustomAuthenticationFilter.java`

### 076-2 시큐리티 401·403 응답을 잭슨으로

- **[링크](https://github.com/bin0421/NewSBB-6/commit/acef288c93082075a5575cc4b1304fb9733bf147)**
- **원인** : 시큐리티 설정의 401·403 응답(070-3)도 문자열 틀로 JSON 을 만든다. 필터처럼 `RsData` 객체를 잭슨으로 바꾼다(125강).
- **작업**
  - 수정 : `SecurityConfig`
    - `ObjectMapper` 주입
    - `authenticationEntryPoint` 의 본문 : `objectMapper.writeValueAsString(new RsData<Void>("401-1", "로그인 후 이용해주세요."))`
    - `accessDeniedHandler` 의 본문 : `objectMapper.writeValueAsString(new RsData<Void>("403-1", "권한이 없습니다."))`
- **설명**
  - 역할
    - `SecurityConfig` 의 `authenticationEntryPoint`, `accessDeniedHandler` : 주입받은 `ObjectMapper` 로 `RsData`(`401-1`, `403-1`)를 JSON 으로 바꿔 응답한다.
  - 해결 : 컨트롤러, 필터, 시큐리티가 만드는 실패 응답이 모두 같은 `RsData` 모양(`resultCode`, `msg`, `data`)이 됐다. 테스트를 바꾸지 않았고 모두(53개) 통과한다. 실행 확인 : 인증 정보 없이 내 정보 → `401` / `{"resultCode":"401-1","msg":"로그인 후 이용해주세요.","data":null}`, `Bearer user1` 로 관리자 회원 목록 → `403` / `{"resultCode":"403-1","msg":"권한이 없습니다.","data":null}`, 둘 다 `application/json;charset=UTF-8` 에 한글 정상. 인증 정보 없이 보호된 API 를 부르면 `Set-Cookie: JSESSIONID=...` 가 붙는다. 시큐리티가 로그인 뒤 돌아갈 요청을 세션에 저장하기 때문이다(080 에서 다시 본다).

    ```mermaid
    flowchart LR
      A["컨트롤러 예외 처리"] --> R["RsData"]
      B["CustomAuthenticationFilter 실패"] --> R
      C["시큐리티 401·403"] --> R
      R -->|"ObjectMapper"| J["같은 모양의 JSON: resultCode, msg, data"]
    ```
  - 강사 저장소 : [125-3 커밋](https://github.com/jhs512/p-14181-2/commit/d263b416fd6953c54f2ca085d2b09f5c2da69c8c) `SecurityConfig.java`

### 077 Ut.json 도입

- **[링크](https://github.com/bin0421/NewSBB-6/commit/7a324f11a4d5e395d7d8c92573d734119dd812ed)**
- **원인** : JSON 이 필요한 클래스마다 `ObjectMapper` 를 주입받고 `writeValueAsString` 의 예외를 신경 써야 한다. 어디서든 한 줄로 JSON 을 만들 수 있게 유틸 함수로 모은다(126강).
- **작업**
  - 추가 : `Ut.json.toString(object)`, `Ut.json.toString(object, defaultValue)` — 객체를 JSON 문자열로 바꾼다. 실패하면 `defaultValue`(기본 `null`)
    - 이 단계에서는 `Ut.json` 안에서 `new ObjectMapper()` 로 만든 객체를 쓴다
  - 수정 : `CustomAuthenticationFilter`, `SecurityConfig` — `ObjectMapper` 주입을 빼고 `Ut.json.toString(...)` 사용
- **설명**
  - 역할
    - `Ut.json.toString(object, defaultValue)` : 객체를 JSON 문자열로 바꾸고, 실패하면 예외 대신 `defaultValue`(기본 `null`)를 돌려준다. `Ut.jwt`(049)처럼 정적 중첩 클래스로 묶어 쓰는 쪽에서 `Ut.json.toString(rsData)` 로 읽힌다. 이 단계에서는 안에서 `new ObjectMapper()` 로 만든 객체를 쓴다.
    - `CustomAuthenticationFilter`, `SecurityConfig` : `ObjectMapper` 를 주입받지 않고 `Ut.json.toString(...)` 한 줄로 JSON 을 만든다.
  - 해결 : JSON 이 필요한 곳마다 `ObjectMapper` 주입과 `writeValueAsString` 예외 처리를 신경 쓰지 않아도 된다. 테스트를 바꾸지 않았고 모두(53개) 통과한다. 실행 확인 : 076-2 와 같은 응답(`401-2`, `401-3`, `401-1`, `403-1`, 모두 `"data":null` 포함 한 줄 JSON, 한글 정상). 다만 `new ObjectMapper()` 는 스프링부트가 `application.yaml` 의 잭슨 설정을 적용해 만든 객체와 다르다(078-1 에서 바꾼다).
  - 강사 저장소 : [126 커밋](https://github.com/jhs512/p-14181-2/commit/45f40f9e927d7488fd5f2aeb4a0285313c8bbe4d) `Ut.java` `CustomAuthenticationFilter.java` `SecurityConfig.java`

### 078-1 Ut.json 이 스프링의 ObjectMapper 사용

- **[링크](https://github.com/bin0421/NewSBB-6/commit/718bbf3abc72dc2386f99b8f70f278651bcbd082)**
- **원인** : 077 의 `Ut.json` 은 `new ObjectMapper()` 로 따로 만든 객체를 쓴다. 이 객체에는 스프링부트가 `application.yaml` 의 잭슨 설정을 적용해 만든 `ObjectMapper` 의 설정이 없다. 앱 전체가 같은 JSON 규칙을 쓰도록 스프링의 것 하나로 통일한다(127강).
- **작업**
  - 수정 : `AppConfig` — 정적 필드 `objectMapper`(`@Getter`)와, 스프링 빈을 받아 그 필드에 넣는 `@Autowired` setter 추가
  - 수정 : `Ut.json.toString` — `new ObjectMapper()` 를 지우고 `AppConfig.getObjectMapper()` 사용
- **설명**
  - 역할
    - `AppConfig.objectMapper` : 스프링 빈 `ObjectMapper` 를 `@Autowired` setter 로 받아 정적 필드에 담아 두고 `AppConfig.getObjectMapper()` 로 내준다. 정적 필드에 빈을 넣는 방법은 `AppConfig.environment`(54강)와 같다.
    - `Ut.json.toString` : 따로 만든 객체 대신 `AppConfig.getObjectMapper()` 를 쓴다.
  - 해결 : 앱 전체가 설정 파일의 잭슨 설정이 적용된 `ObjectMapper` 하나로 JSON 을 만든다. 강의가 짚는 대로 객체 하나를 아끼려는 것이 아니라 JSON 규칙을 통일하려는 것이다. 테스트를 바꾸지 않았고 모두(53개) 통과하며, 응답은 077 과 같다(`401-2`, `401-3`, `401-1`, `403-1`). 하지만 `standard` 패키지의 `Ut` 가 `global` 의 스프링 설정 클래스를 알게 된 좋지 않은 구조라 078-2 에서 고친다.

    ```mermaid
    flowchart LR
      A["스프링 ObjectMapper 빈"] -->|"Autowired setter"| B["AppConfig 정적 필드"]
      C["Ut.json, standard 패키지"] -->|"import 해서 꺼내 씀"| B
    ```
  - 강사 저장소 : [127 커밋](https://github.com/jhs512/p-14181-2/commit/adbdd384ba023a1c3665b7962bb6bcdb1ff21a29) `AppConfig.java` `Ut.java`

### 078-2 Ut 가 AppConfig 를 모르게

- **[링크](https://github.com/bin0421/NewSBB-6/commit/90980198e1e2ea860855e935f1ad6f1f3491e056)**
- **원인** : 078-1 에서 `standard` 패키지의 `Ut` 가 `global.app.AppConfig` 를 import 한다. `standard` 의 클래스는 스프링도, 이 프로젝트의 다른 패키지도 몰라야 다른 프로젝트에 그대로 가져가 쓸 수 있다. 방향을 뒤집어, 스프링 쪽(`AppConfig`)이 `Ut` 에 `ObjectMapper` 를 넣어 준다(127강).
- **작업**
  - 수정 : `Ut.json` — `public static ObjectMapper objectMapper` 필드를 두고 그것을 쓴다. `AppConfig` import 삭제
  - 수정 : `AppConfig` — `@PostConstruct` 메서드에서 `Ut.json.objectMapper = objectMapper` 로 넣는다
- **설명**
  - 역할
    - `Ut.json.objectMapper` : `Ut` 가 쓸 `ObjectMapper` 를 받아 두는 공개 정적 필드. `Ut` 는 이제 `AppConfig` 를 import 하지 않는다.
    - `AppConfig` 의 `@PostConstruct` 메서드 : 의존성 주입(`@Autowired` setter 포함)이 끝난 뒤 한 번 실행되어, 스프링의 `ObjectMapper` 를 `Ut.json.objectMapper` 에 넣어 준다.
  - 해결 : 의존 방향이 뒤집혀 `global → standard` 하나뿐이다. `src/main/java/com/back/standard` 안에는 `com.back` 의 다른 패키지를 import 하는 줄이 없어, `standard` 를 다른 프로젝트에 그대로 가져가 쓸 수 있다. 테스트를 바꾸지 않았고 모두(53개) 통과하며, 응답은 078-1 과 같다.

    ```mermaid
    flowchart LR
      subgraph 이전
        U1["Ut, standard"] -->|"import"| A1["AppConfig, global"]
      end
      subgraph 이후
        A2["AppConfig, global"] -->|"PostConstruct 에서 objectMapper 넣어 줌"| U2["Ut, standard"]
      end
    ```
  - 강사 저장소 : [127-2 커밋](https://github.com/jhs512/p-14181-2/commit/51d337e5322a406f8a47b4ad5880cca20915a909) `AppConfig.java` `Ut.java`

### 079 액션 메서드 @Operation 점검

- **[링크](https://github.com/bin0421/NewSBB-6/commit/2ccf7e2be36fa9d6c93cdb64a2f80e1f7631a73e)**
- **원인** : 액션 메서드를 추가하다 보면 `@Transactional` 이나 `@Operation` 을 빠뜨리기 쉽다. 주기적으로 모든 액션 메서드를 점검한다(128강).
- **작업**
  - 수정 : `@Operation(summary = ...)` 추가
    - `ApiV1MemberController` : 가입, 로그인, 로그아웃, 내 정보
    - `ApiV1AdmMemberController` : 다건 조회, 단건 조회
    - `ApiV1AdmPostController` : 전체 글 개수
- **설명**
  - 역할
    - `@Operation(summary = ...)` : Swagger(OpenAPI) 문서에 각 API 의 요약을 보여 준다. 모든 액션 메서드에 붙인다.
    - 점검 기준 : DB 쓰기(생성·수정·삭제)가 있으면 `@Transactional`, 조회만 하면 `@Transactional(readOnly = true)`, DB 를 쓰지 않으면(로그아웃은 쿠키만 지운다) 붙이지 않는다.
  - 해결 : 점검해 보니 `@Transactional` 은 모두 기준에 맞았고, 회원·관리자 컨트롤러의 `@Operation` 7개만 빠져 있어 채웠다. 실행 확인 : `/v3/api-docs` 의 API 19개가 모두 `summary` 를 갖는다. 테스트를 바꾸지 않았고 모두(53개) 통과한다.
  - 강사 저장소 : [128 커밋](https://github.com/jhs512/p-14181-2/commit/4ff6d59c57303c08d7bf960992d54169875dc749) `ApiV1MemberController.java` `ApiV1AdmMemberController.java` `ApiV1AdmPostController.java`

### 080 쓰지 않는 시큐리티 기능 끄기

- **[링크](https://github.com/bin0421/NewSBB-6/commit/6cf0707258d64effc883380d1df1083e8211ea12)**
- **원인** : 폼 로그인, 로그아웃 페이지, HTTP Basic 인증, 세션 관리는 화면을 그리는 서버(타임리프 등)를 위한 시큐리티 기능이다. 이 REST API 는 쓰지 않는다. 필수는 아니지만 쓰지 않는 기능은 명시적으로 꺼 두면 설정을 읽는 사람이 바로 알 수 있다(129강).
- **작업**
  - 수정 : `SecurityConfig` — `formLogin`, `logout`, `httpBasic`, `sessionManagement` 를 `AbstractHttpConfigurer::disable` 로 끈다
- **설명**
  - 역할
    - `SecurityConfig` 의 `formLogin`, `logout`, `httpBasic`, `sessionManagement` 끄기 : 화면을 그리는 서버용 기능을 이 REST API 가 쓰지 않는다는 것을 설정에서 바로 보이게 한다.
  - 해결 : 쓰지 않는 시큐리티 기본 동작이 사라졌다. 테스트를 바꾸지 않았고 모두(53개) 통과한다. 실행 확인 (바꾸기 전·후) : `POST /logout` 은 `302`(시큐리티 기본 로그아웃) → `404`(이 앱의 로그아웃은 `DELETE /api/v1/members/logout`). `GET /login` 은 전·후 모두 `404`(058 에서 직접 `SecurityFilterChain` 을 등록한 뒤로 기본 로그인 페이지는 이미 없었다). `Authorization: Basic ...` 은 전·후 모두 우리 필터가 `401-2` 로 거절한다. `Bearer user1` 내 정보 `200`, 인증 정보 없음 `401-1` 은 그대로다. 알려진 점 : 인증 정보 없이 보호된 API 를 부르면 여전히 `Set-Cookie: JSESSIONID=...` 가 온다. 세션 관리가 아니라 시큐리티의 요청 캐시가 만드는 쿠키이고, 참조도 그대로라 바꾸지 않았다.
  - 강사 저장소 : [129 커밋](https://github.com/jhs512/p-14181-2/commit/972bbd778a96f9987549ed3c831270ade82f4bb3) `SecurityConfig.java`

### 081-1 @WithUserDetails 적용 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/afcb2b7719ffb895cea9fd7005ac332284b32d75)**
- **원인** : 인증 과정 자체를 시험하지 않는 테스트도 매번 회원을 찾고 apiKey 를 꺼내 `Authorization` 헤더를 붙인다. 스프링 시큐리티 테스트의 `@WithUserDetails("아이디")` 를 쓰면 테스트가 그 회원으로 인증된 상태로 시작한다(130강).
- **작업**
  - 수정 : 관리자 회원 다건조회 테스트 `t1` — `@WithUserDetails("admin")` 을 붙이고, 회원 조회·apiKey·`Authorization` 헤더 코드 삭제
- **설명**
  - 역할
    - 관리자 회원 다건조회 `t1` : `@WithUserDetails("admin")` 으로 admin 으로 인증된 상태에서 시작해 목록을 받는지 확인한다. 회원 조회·apiKey·`Authorization` 헤더 준비 코드가 없어졌다. 먼저 이 테스트 하나에만 적용해 본다.
  - 실패 이유 : `@WithUserDetails` 는 `UserDetailsService` 빈으로 회원을 불러와 시큐리티 컨텍스트에 넣는다. 이 앱에는 구현체가 없어 스프링부트가 기본으로 만든 메모리 사용자 저장소에서 `admin` 을 찾다가 `UsernameNotFoundException: user not found` 가 난다. 테스트는 `Unable to create SecurityContext using @WithUserDetails(... value="admin")` 로 실패한다.

    ```mermaid
    sequenceDiagram
      participant 테스트 as 테스트 t1
      participant 시큐리티테스트 as WithUserDetails 처리
      participant 저장소 as 기본 메모리 사용자 저장소
      테스트->>시큐리티테스트: admin 으로 인증된 상태 요청
      시큐리티테스트->>저장소: loadUserByUsername admin
      저장소-->>시큐리티테스트: UsernameNotFoundException
      시큐리티테스트-->>테스트: SecurityContext 를 만들 수 없음
    ```
  - 강사 저장소 : [130 커밋](https://github.com/jhs512/p-14181-2/commit/dfc7c5e152a481598b0151a712180bd39f524986) `ApiV1AdmMemberControllerTest.java`

### 081-2 UserDetailsService 구현

- **[링크](https://github.com/bin0421/NewSBB-6/commit/c9cc7f4dc4c5512e791db23d9e6fb4dee2184e5c)**
- **원인** : `@WithUserDetails` 가 회원을 불러올 `UserDetailsService` 구현체가 없다(130강).
- **작업**
  - 추가 : `CustomUserDetailsService` — `loadUserByUsername(username)` 이 `MemberService.findByUsername` 으로 회원을 찾아 `SecurityUser`(id, username, 이름, 권한)로 돌려준다. 없으면 `UsernameNotFoundException`
  - 추가 : `Member.getAuthorities()` — 관리자면 `ROLE_ADMIN` 을 담은 권한 목록
  - 수정 : `CustomAuthenticationFilter` — 필터 안에서 만들던 권한 목록(069)을 `member.getAuthorities()` 로 바꿈
- **설명**
  - 역할
    - `CustomUserDetailsService.loadUserByUsername` : 아이디로 회원을 찾아 `SecurityUser`(id, username, 이름, 권한)로 돌려주고, 없으면 `UsernameNotFoundException` 을 던진다. REST API 의 실제 요청은 우리 필터가 인증하므로 쓰지 않는다. 원래 폼 로그인에서 아이디로 회원을 찾아 비밀번호를 비교하는 데 쓰이며, 이 앱에서는 `@WithUserDetails` 테스트를 위해 둔다.
    - `Member.getAuthorities()` : 관리자면 `ROLE_ADMIN` 을 담은 권한 목록을 준다. 필터와 `CustomUserDetailsService` 가 이 한 곳의 규칙을 같이 쓴다.
    - `CustomAuthenticationFilter` : 직접 만들던 권한 목록(069) 대신 `member.getAuthorities()` 를 쓴다.
  - 해결 : `@WithUserDetails` 가 우리 회원을 불러올 수 있어 081-1 테스트가 통과하고, 모든 테스트(53개)가 통과한다. 실행 확인 : 앱 시작 로그의 `Using generated security password: ...` 가 사라졌다(`UserDetailsService` 빈이 없을 때 스프링부트가 메모리 사용자를 만들며 남기던 줄, 081-1 에는 1번, 이 단계는 0번). `Bearer admin` 관리자 회원 목록 `200`, 글 개수 `{"all":3}`, `Bearer user1` 관리자 API `403-1` 은 그대로다.

    ```mermaid
    classDiagram
      class Member {
        getAuthorities()
      }
      class CustomUserDetailsService {
        loadUserByUsername(username)
      }
      class CustomAuthenticationFilter
      class SecurityUser
      CustomUserDetailsService ..> Member : 회원 조회
      CustomUserDetailsService ..> SecurityUser : 생성
      CustomAuthenticationFilter ..> Member : 권한 사용
      CustomAuthenticationFilter ..> SecurityUser : 생성
    ```
  - 강사 저장소 : [130-2 커밋](https://github.com/jhs512/p-14181-2/commit/4c2967c31c41f19037296d6351d8eff5f756faca) `CustomUserDetailsService.java` `Member.java` `CustomAuthenticationFilter.java`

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
  - 역할
    - `@WithUserDetails` 를 붙인 테스트 19개 : 인증 과정은 시험하지 않고, 정해진 회원으로 인증된 상태에서 각 API 의 결과(권한, 작성자 확인 등)를 확인한다. 작성자 글·댓글 테스트는 DB 에서 작성자를 찾는 대신 아이디를 직접 적는다(1번 글·댓글의 작성자는 `BaseInitData` 의 `user1`). 작성자가 아닌 회원은 참조의 `user3` 대신 지금까지처럼 `user2` 이고, 이 저장소에만 있는 관리자 글 개수 `t2` 도 바꿨다.
    - 그대로 둔 테스트 : apiKey·액세스 토큰·쿠키로 인증하는 과정 자체를 시험하는 테스트(내 정보 with apiKey Cookie, accessToken 우선, 재발급 등, 글 작성 with wrong apiKey 등)와 인증 정보 없는 요청 테스트. 헤더·쿠키가 테스트의 내용이기 때문이다.
  - 해결 : 반복되던 인증 준비 코드가 사라지고 테스트가 확인하려는 내용만 남았다. 이 저장소의 테스트는 번호·사용자가 참조와 달라 참조 변경을 그대로 적용하지 않고 같은 규칙으로 직접 바꿨다. 모든 테스트(53개)가 통과한다.
  - 강사 저장소 : [130-3 커밋](https://github.com/jhs512/p-14181-2/commit/3a603bf946ac897400158f28f48e334c82a32a7d) `ApiV1PostControllerTest.java` `ApiV1PostCommentControllerTest.java` `ApiV1AdmMemberControllerTest.java` (결정 사항 19)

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
  - 역할
    - 로그인 테스트 `t3` : 로그인 응답의 `apiKey`, `accessToken` 쿠키가 각각 도메인 `localhost`, `Secure`, `SameSite=Strict`, 만료 1년(`60 * 60 * 24 * 365` 초)인지 확인한다.
    - 로그아웃 테스트 `t9` : 그대로 둔다. 값이 빈 쿠키의 `getMaxAge()` 가 `0`(바로 삭제)인지 계속 확인한다.
  - 실패 이유 : 지금 쿠키에는 도메인·Secure·SameSite·만료 설정이 없어 첫 검사에서 `expected: "localhost" but was: null` 로 실패한다.
  - 강사 저장소 : 테스트 없음, 구현은 [131 커밋](https://github.com/jhs512/p-14181-2/commit/ed23746c634a94dab032e730bdb2db04d4b6e104) (결정 사항 19)

### 082-2 쿠키 Secure·SameSite·만료 1년

- **[링크](https://github.com/bin0421/NewSBB-6/commit/edae3fe23ecf757ddd87a38e138a72563c67334f)**
- **원인** : 082-1 테스트가 인증 쿠키의 도메인·Secure·SameSite·만료 1년을 요구한다(131강).
- **작업**
  - 수정 : `Rq.setCookie`
    - 추가 : `setDomain("localhost")`, `setSecure(true)`, `setAttribute("SameSite", "Strict")`
    - 만료 : 값이 비면 `setMaxAge(0)`(삭제), 아니면 `setMaxAge(60 * 60 * 24 * 365)`(1년)
- **설명**
  - 역할
    - `Rq.setCookie` : 인증 쿠키를 만드는 한 곳. 이제 모든 인증 쿠키에 `Domain=localhost`, `Secure`(HTTPS 에서만 전송, localhost 는 예외로 허용), `SameSite=Strict`(다른 사이트에서 시작된 요청에는 안 보냄)를 붙이고, 값이 있으면 1년, 비어 있으면 0(삭제)으로 만료를 정한다.
  - 해결 : 로그인 쿠키가 브라우저를 닫아도 1년 동안 남아 로그인이 유지되고, CSRF 에 쓰일 수 있는 교차 사이트 요청에는 실리지 않는다. 082-1 테스트와 전체 테스트(53개)가 통과하고, 실제 응답에 `Max-Age=31536000; Domain=localhost; Path=/; Secure; HttpOnly; SameSite=Strict` 가 붙는다.

    ```mermaid
    stateDiagram-v2
      [*] --> 저장됨 : 로그인, Max-Age 1년
      저장됨 --> 저장됨 : 브라우저 재시작
      저장됨 --> 삭제됨 : 로그아웃, Max-Age 0
      저장됨 --> 삭제됨 : 1년 지남
      삭제됨 --> [*]
    ```
  - 강사 저장소 : [131 커밋](https://github.com/jhs512/p-14181-2/commit/ed23746c634a94dab032e730bdb2db04d4b6e104) `Rq.java`

### 083-1 CORS 사전 요청 테스트 추가 (실패)

- **[링크](https://github.com/bin0421/NewSBB-6/commit/d4142dde6a961ca9378310fad1abd45d82bf8429)**
- **원인** : 브라우저는 다른 오리진(예: `http://localhost:3000` 의 프론트엔드)에서 JSON 을 POST 하기 전에 같은 주소로 `OPTIONS` 사전 요청(preflight)을 보낸다. 이 요청에는 인증 쿠키·헤더가 실리지 않는다. 지금 CORS 설정은 스프링 MVC 의 `WebMvcConfig` 에만 있고, 시큐리티는 그보다 앞에서 `/api/*/**` 의 인증되지 않은 요청을 막는다. 그래서 사전 요청이 401 로 막힌다. 강사 저장소에는 테스트가 없다. 이 저장소는 먼저 테스트로 적는다(132강, 결정 사항 19).
- **작업**
  - 추가 : 글 테스트 `t18`("글 작성 CORS 사전 요청, 허용된 오리진") — `Origin: http://localhost:3000`, `Access-Control-Request-Method: POST` 로 `OPTIONS /api/v1/posts` → `200`, `Access-Control-Allow-Origin: http://localhost:3000`, `Access-Control-Allow-Credentials: true`
  - 추가 : 글 테스트 `t19`("글 작성 CORS 사전 요청, 허용되지 않은 오리진") — `Origin: https://evil.example.com` → `403`, `Access-Control-Allow-Origin` 헤더 없음
- **설명**
  - 역할
    - 글 테스트 `t18` : 허용된 오리진의 사전 요청(OPTIONS)이 인증 없이도 `200` 과 CORS 허용 헤더를 받는지 확인한다.
    - 글 테스트 `t19` : 허용되지 않은 오리진의 사전 요청은 `403` 이고 허용 헤더가 없는지 확인한다.
  - 실패 이유 : 사전 요청에는 쿠키·`Authorization` 헤더가 없어서, CORS 설정(`WebMvcConfig`)까지 가기 전에 시큐리티가 `/api/*/**` 인증 규칙으로 `401` 을 돌려준다. 두 테스트 모두 `Status expected:<200>`·`<403> but was:<401>` 로 실패한다. 실제 서버에서도 같다.

    ```mermaid
    sequenceDiagram
      participant 브라우저
      participant 시큐리티
      participant MVC as 스프링 MVC CORS 설정
      브라우저->>시큐리티: OPTIONS /api/v1/posts, Origin localhost:3000, 쿠키 없음
      시큐리티-->>브라우저: 401 로그인 후 이용해주세요
      Note over 시큐리티,MVC: MVC 의 CORS 설정까지 가지 못함
      Note over 브라우저: 본 요청 POST 를 보내지 않음
    ```
  - 강사 저장소 : 테스트 없음, 구현은 [132 커밋](https://github.com/jhs512/p-14181-2/commit/c74dba0b1ab2bb2fb05c3035da9209e9fc66ec90) (결정 사항 19)

### 083-2 시큐리티 CORS 설정

- **[링크](https://github.com/bin0421/NewSBB-6/commit/db8365b631081b20ee5f77771dd666052ecd99b3)**
- **원인** : CORS 는 시큐리티가 인증·인가를 보기 전에 처리해야 사전 요청이 막히지 않는다. CORS 설정을 시큐리티로 옮긴다(132강).
- **작업**
  - 수정 : `SecurityConfig`
    - `.cors(cors -> cors.configurationSource(corsConfigurationSource()))`
    - `corsConfigurationSource()` 빈 추가 — `/api/**` 에 허용 오리진 `https://cdpn.io`, `http://localhost:3000` / 메서드 `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS` / 헤더 모두 / 자격 증명(쿠키) 허용
  - 삭제 : `WebMvcConfig` (스프링 MVC 의 CORS 설정, 시큐리티 설정과 중복)
- **설명**
  - 역할
    - `SecurityConfig` 의 `.cors(...)` : 시큐리티의 `CorsFilter` 가 필터 체인 앞쪽에서 CORS 를 처리해, 사전 요청에는 인증 필터나 `authorizeHttpRequests` 까지 가지 않고 직접 응답한다.
    - `corsConfigurationSource()` 빈 : `/api/**` 에 허용 오리진(`https://cdpn.io`, `http://localhost:3000`), 메서드, 헤더, 자격 증명(쿠키) 허용을 정한다. 자격 증명을 허용할 때는 오리진을 `*` 로 둘 수 없어 하나씩 적는다.
    - `WebMvcConfig` 삭제 : 스프링 MVC 의 CORS 설정은 시큐리티 설정과 중복이라 없앤다.
  - 해결 : 사전 요청이 인증 규칙에 막히지 않아, 다른 오리진의 프론트엔드가 쿠키를 실어 API 를 부를 수 있다. 083-1 테스트가 통과해 모든 테스트(55개)가 통과한다. 실행 확인 (실제 서버) : 허용된 오리진의 `OPTIONS /api/v1/posts` → `200` 과 `Access-Control-Allow-Origin: http://localhost:3000`, `Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS`, `Access-Control-Allow-Credentials: true` 등. 허용되지 않은 오리진 → `403` / `Invalid CORS request`. `GET /api/v1/posts/1` 단순 요청은 083-1 때와 같이 `200` 과 CORS 헤더.

    ```mermaid
    sequenceDiagram
      participant 브라우저
      participant 코스 as 시큐리티 CorsFilter
      participant 인증 as 인증 필터와 인가 규칙
      브라우저->>코스: OPTIONS /api/v1/posts, Origin localhost:3000
      코스-->>브라우저: 200, Allow-Origin, Allow-Credentials
      브라우저->>코스: 본 요청 POST, 쿠키 포함
      코스->>인증: 통과
      인증-->>브라우저: 인증 후 응답
    ```
  - 강사 저장소 : [132 커밋](https://github.com/jhs512/p-14181-2/commit/c74dba0b1ab2bb2fb05c3035da9209e9fc66ec90) `SecurityConfig.java` `WebMvcConfig.java`
