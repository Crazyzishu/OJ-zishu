/*
账号 密码

表名规则：
1. 表名小写
2. 多个单词用下划线隔开
3. 全部以 tb 开头

字符串区别：
char    定长  char(10)
varchar 动态空间 varchar(10)

追踪数据创建、修改历史用于责任人定位
*/


/* ==================== 系统用户表 ==================== */
create table tb_sys_user (
                             user_id      bigint unsigned not null comment '用户id（主键）',
                             user_account varchar(20) not null comment '账号',
                             nick_name    varchar(20) comment '昵称',
                             password     char(60) not null comment '密码',
                             create_by    bigint unsigned not null comment '创建人',
                             create_time  datetime not null comment '创建时间',
                             update_by    bigint unsigned comment '更新人',
                             update_time  datetime comment '更新时间',
                             primary key (user_id),
                             unique key idx_user_account (user_account)
);


/* ==================== 题库管理 ==================== */
/*
B端：
列表、添加题目、编辑、删除

C端：
题库列表、热榜、答题、竞赛答题、竞赛练习

设计要求：
1. 满足需求
2. 避免冗余
3. 预留扩展
*/

/*
题目示例：
[
    {
        "input": "1 2",
        "output": "3"
    }
]
*/

create table tb_question(
                            question_id bigint unsigned not null comment '题目id',
                            title varchar(50) not null comment '题目标题',
                            difficulty tinyint not null comment '题目难度 1简单 2中等 3困难',
                            time_limit int not null comment '时间限制(ms)',
                            space_limit int not null comment '空间限制(byte)',
                            content varchar(1000) not null comment '题目内容',
                            question_case varchar(1000) comment '题目用例',
                            default_code varchar(500) not null comment '默认代码块',
                            main_fuc varchar(500) not null comment 'main函数',
                            create_by bigint unsigned not null comment '创建人',
                            create_time datetime not null comment '创建时间',
                            update_by bigint unsigned comment '更新人',
                            update_time datetime comment '更新时间',
                            primary key(question_id)
);


/* ==================== 竞赛管理 ==================== */
/*
B端：
列表、新增、编辑、删除、发布、撤销发布

C端：
竞赛列表、报名、我的竞赛、竞赛答题、竞赛练习、排名、消息

是否开赛：实时计算，无需字段
*/

create table tb_exam (
                         exam_id bigint unsigned not null comment '竞赛id（主键）',
                         title varchar(50) not null comment '竞赛标题',
                         start_time datetime not null comment '竞赛开始时间',
                         end_time datetime not null comment '竞赛结束时间',
                         status tinyint not null default '0' comment '发布状态 0未发布 1已发布',
                         create_by bigint unsigned not null comment '创建人',
                         create_time datetime not null comment '创建时间',
                         update_by bigint unsigned comment '更新人',
                         update_time datetime comment '更新时间',
                         primary key(exam_id)
);


/*
题目和竞赛：多对一关系
*/

create table tb_exam_question (
                                  exam_question_id bigint unsigned not null comment '竞赛题目关系id（主键）',
                                  question_id bigint unsigned not null comment '题目id',
                                  exam_id bigint unsigned not null comment '竞赛id',
                                  question_order int not null comment '题目顺序',
                                  create_by bigint unsigned not null comment '创建人',
                                  create_time datetime not null comment '创建时间',
                                  update_by bigint unsigned comment '更新人',
                                  update_time datetime comment '更新时间',
                                  primary key(exam_question_id)
);


/* ==================== 用户管理（C端） ==================== */
/*
B端：
用户列表、状态修改

C端：
登录、注册、个人中心
*/

create table tb_user(
                        user_id bigint unsigned not null comment '用户id（主键）',
                        nick_name varchar(20) comment '用户昵称',
                        head_image varchar(100) comment '用户头像',
                        sex tinyint comment '性别 1男 2女',
                        phone char(11) not null comment '手机号',
                        code char(6) comment '验证码',
                        email varchar(20) comment '邮箱',
                        wechat varchar(20) comment '微信号',
                        school_name varchar(20) comment '学校',
                        major_name varchar(20) comment '专业',
                        introduce varchar(100) comment '个人介绍',
                        status tinyint not null comment '状态 0拉黑 1正常',
                        create_by bigint unsigned not null comment '创建人',
                        create_time datetime not null comment '创建时间',
                        update_by bigint unsigned comment '更新人',
                        update_time datetime comment '更新时间',
                        primary key(user_id)
);


/* ==================== 用户竞赛关系 ==================== */

create table tb_user_exam(
                             user_exam_id bigint unsigned not null comment '用户竞赛关系id',
                             user_id bigint unsigned not null comment '用户id',
                             exam_id bigint unsigned not null comment '竞赛id',
                             score int unsigned comment '得分',
                             exam_rank int unsigned comment '排名',
                             create_by bigint unsigned not null comment '创建人',
                             create_time datetime not null comment '创建时间',
                             update_by bigint unsigned comment '更新人',
                             update_time datetime comment '更新时间',
                             primary key(user_exam_id)
);


/* ==================== 用户提交记录 ==================== */

create table tb_user_submit(
                               submit_id bigint unsigned not null comment '提交记录id',
                               user_id bigint unsigned not null comment '用户id',
                               question_id bigint unsigned not null comment '题目id',
                               exam_id bigint unsigned comment '竞赛id',
                               program_type tinyint not null comment '代码类型 0Java 1CPP',
                               user_code text not null comment '用户代码',
                               pass tinyint not null comment '是否通过 0未通过 1通过',
                               exe_message varchar(500) not null comment '执行结果',
                               score int not null default '0' comment '得分',
                               create_by bigint unsigned not null comment '创建人',
                               create_time datetime not null comment '创建时间',
                               update_by bigint unsigned comment '更新人',
                               update_time datetime comment '更新时间',
                               primary key(submit_id)
);


/* ==================== 站内信设计 ==================== */
/*
支持：
1. 用户 ↔ 用户
2. 系统 ↔ 用户
3. 系统 ↔ 用户群
*/


/* 消息内容表 */
create table tb_message_text(
                                text_id bigint unsigned not null comment '消息内容id（主键）',
                                message_title varchar(10) not null comment '消息标题',
                                message_content varchar(200) not null comment '消息内容',
                                create_by bigint unsigned not null comment '创建人',
                                create_time datetime not null comment '创建时间',
                                update_by bigint unsigned comment '更新人',
                                update_time datetime comment '更新时间',
                                primary key(text_id)
);


/* 消息表 */
create table tb_message(
                           message_id bigint unsigned not null comment '消息id（主键）',
                           text_id bigint unsigned not null comment '消息内容id',
                           send_id bigint unsigned not null comment '发送人id',
                           rec_id bigint unsigned not null comment '接收人id',
                           create_by bigint unsigned not null comment '创建人',
                           create_time datetime not null comment '创建时间',
                           update_by bigint unsigned comment '更新人',
                           update_time datetime comment '更新时间',
                           primary key(message_id)
);
