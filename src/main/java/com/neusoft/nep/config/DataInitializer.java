package com.neusoft.nep.config;

import com.neusoft.nep.entity.*;
import com.neusoft.nep.mapper.*;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class DataInitializer implements InitializingBean {

    @Resource private PasswordEncoder passwordEncoder;
    @Resource private GridRegionMapper gridRegionMapper;
    @Resource private NepgUserMapper nepgUserMapper;
    @Resource private NepmUserMapper nepmUserMapper;
    @Resource private NepsUserMapper nepsUserMapper;
    @Resource private SupervisionReportMapper reportMapper;
    @Resource private TaskAssignmentMapper assignmentMapper;
    @Resource private AqiMeasurementMapper measurementMapper;

    private static final Map<String, String[]> CHINA_REGIONS = new LinkedHashMap<>();
    public static final String[][] GRID_USER_INFO = {
        {"GRID001","李检测","13800001001","辽宁省","沈阳"},
        {"GRID002","王环保","13800001002","辽宁省","大连"},
        {"GRID003","赵监测","13800001003","广东省","广州"},
        {"GRID004","周京城","13800001004","北京市","东城区"},
        {"GRID005","陈沪生","13800001005","上海市","黄浦区"},
        {"GRID006","林津门","13800001006","天津市","和平区"},
        {"GRID007","黄渝州","13800001007","重庆市","渝中区"},
        {"GRID008","马冀北","13800001008","河北省","石家庄"},
        {"GRID009","郑晋阳","13800001009","山西省","太原"},
        {"GRID010","孙蒙原","13800001010","内蒙古自治区","呼和浩特"},
        {"GRID011","吴长春","13800001011","吉林省","长春"},
        {"GRID012","钱龙江","13800001012","黑龙江省","哈尔滨"},
        {"GRID013","朱金陵","13800001013","江苏省","南京"},
        {"GRID014","何钱塘","13800001014","浙江省","杭州"},
        {"GRID015","吕庐州","13800001015","安徽省","合肥"},
        {"GRID016","施闽都","13800001016","福建省","福州"},
        {"GRID017","张赣江","13800001017","江西省","南昌"},
        {"GRID018","孔齐鲁","13800001018","山东省","济南"},
        {"GRID019","曹中原","13800001019","河南省","郑州"},
        {"GRID020","严荆楚","13800001020","湖北省","武汉"},
        {"GRID021","华湘江","13800001021","湖南省","长沙"},
        {"GRID022","潘邕城","13800001022","广西壮族自治区","南宁"},
        {"GRID023","苏琼崖","13800001023","海南省","海口"},
        {"GRID024","葛锦城","13800001024","四川省","成都"},
        {"GRID025","范黔中","13800001025","贵州省","贵阳"},
        {"GRID026","彭滇池","13800001026","云南省","昆明"},
        {"GRID027","鲁日光","13800001027","西藏自治区","拉萨"},
        {"GRID028","韦长安","13800001028","陕西省","西安"},
        {"GRID029","昌金城","13800001029","甘肃省","兰州"},
        {"GRID030","马西平","13800001030","青海省","西宁"},
        {"GRID031","袁夏宁","13800001031","宁夏回族自治区","银川"},
        {"GRID032","姜天山","13800001032","新疆维吾尔自治区","乌鲁木齐"},
        {"GRID033","钟香江","13800001033","香港特别行政区","中西区"},
        {"GRID034","穆镜海","13800001034","澳门特别行政区","花地玛堂区"},
        {"GRID035","俞宝岛","13800001035","台湾省","台北"},
    };
    static {
        CHINA_REGIONS.put("北京市",   new String[]{"东城区","西城区","朝阳区","丰台区","石景山区","海淀区","顺义区","通州区","大兴区","房山区","门头沟区","昌平区","平谷区","怀柔区","密云区","延庆区"});
        CHINA_REGIONS.put("上海市",   new String[]{"黄浦区","徐汇区","长宁区","静安区","普陀区","虹口区","杨浦区","闵行区","宝山区","嘉定区","浦东新区","金山区","松江区","青浦区","奉贤区","崇明区"});
        CHINA_REGIONS.put("天津市",   new String[]{"和平区","河东区","河西区","南开区","河北区","红桥区","东丽区","西青区","津南区","北辰区","武清区","宝坻区","滨海新区","宁河区","静海区","蓟州区"});
        CHINA_REGIONS.put("重庆市",   new String[]{"渝中区","万州区","涪陵区","大渡口区","江北区","沙坪坝区","九龙坡区","南岸区","北碚区","綦江区","大足区","渝北区","巴南区","黔江区","长寿区","江津区","合川区","永川区","南川区","璧山区","铜梁区","潼南区","荣昌区","开州区","梁平区","武隆区","城口县","丰都县","垫江县","忠县","云阳县","奉节县","巫山县","巫溪县","石柱县","秀山县","酉阳县","彭水县"});
        CHINA_REGIONS.put("河北省",   new String[]{"石家庄","唐山","秦皇岛","邯郸","邢台","保定","张家口","承德","沧州","廊坊","衡水"});
        CHINA_REGIONS.put("山西省",   new String[]{"太原","大同","阳泉","长治","晋城","朔州","晋中","运城","忻州","临汾","吕梁"});
        CHINA_REGIONS.put("内蒙古自治区", new String[]{"呼和浩特","包头","乌海","赤峰","通辽","鄂尔多斯","呼伦贝尔","巴彦淖尔","乌兰察布","兴安盟","锡林郭勒盟","阿拉善盟"});
        CHINA_REGIONS.put("辽宁省",   new String[]{"沈阳","大连","鞍山","抚顺","本溪","丹东","锦州","营口","阜新","辽阳","盘锦","铁岭","朝阳","葫芦岛"});
        CHINA_REGIONS.put("吉林省",   new String[]{"长春","吉林","四平","辽源","通化","白山","松原","白城","延边"});
        CHINA_REGIONS.put("黑龙江省", new String[]{"哈尔滨","齐齐哈尔","鸡西","鹤岗","双鸭山","大庆","伊春","佳木斯","七台河","牡丹江","黑河","绥化","大兴安岭"});
        CHINA_REGIONS.put("江苏省",   new String[]{"南京","无锡","徐州","常州","苏州","南通","连云港","淮安","盐城","扬州","镇江","泰州","宿迁"});
        CHINA_REGIONS.put("浙江省",   new String[]{"杭州","宁波","温州","嘉兴","湖州","绍兴","金华","衢州","舟山","台州","丽水"});
        CHINA_REGIONS.put("安徽省",   new String[]{"合肥","芜湖","蚌埠","淮南","马鞍山","淮北","铜陵","安庆","黄山","滁州","阜阳","宿州","六安","亳州","池州","宣城"});
        CHINA_REGIONS.put("福建省",   new String[]{"福州","厦门","莆田","三明","泉州","漳州","南平","龙岩","宁德"});
        CHINA_REGIONS.put("江西省",   new String[]{"南昌","景德镇","萍乡","九江","新余","鹰潭","赣州","吉安","宜春","抚州","上饶"});
        CHINA_REGIONS.put("山东省",   new String[]{"济南","青岛","淄博","枣庄","东营","烟台","潍坊","济宁","泰安","威海","日照","临沂","德州","聊城","滨州","菏泽"});
        CHINA_REGIONS.put("河南省",   new String[]{"郑州","开封","洛阳","平顶山","安阳","鹤壁","新乡","焦作","濮阳","许昌","漯河","三门峡","南阳","商丘","信阳","周口","驻马店","济源"});
        CHINA_REGIONS.put("湖北省",   new String[]{"武汉","黄石","十堰","宜昌","襄阳","鄂州","荆门","孝感","荆州","黄冈","咸宁","随州","恩施"});
        CHINA_REGIONS.put("湖南省",   new String[]{"长沙","株洲","湘潭","衡阳","邵阳","岳阳","常德","张家界","益阳","郴州","永州","怀化","娄底","湘西"});
        CHINA_REGIONS.put("广东省",   new String[]{"广州","韶关","深圳","珠海","汕头","佛山","江门","湛江","茂名","肇庆","惠州","梅州","汕尾","河源","阳江","清远","东莞","中山","潮州","揭阳","云浮"});
        CHINA_REGIONS.put("广西壮族自治区", new String[]{"南宁","柳州","桂林","梧州","北海","防城港","钦州","贵港","玉林","百色","贺州","河池","来宾","崇左"});
        CHINA_REGIONS.put("海南省",   new String[]{"海口","三亚","三沙","儋州","五指山","琼海","文昌","万宁","东方","定安","屯昌","澄迈","临高","白沙","昌江","乐东","陵水","保亭","琼中"});
        CHINA_REGIONS.put("四川省",   new String[]{"成都","自贡","攀枝花","泸州","德阳","绵阳","广元","遂宁","内江","乐山","南充","眉山","宜宾","广安","达州","雅安","巴中","资阳","阿坝","甘孜","凉山"});
        CHINA_REGIONS.put("贵州省",   new String[]{"贵阳","六盘水","遵义","安顺","毕节","铜仁","黔西南","黔东南","黔南"});
        CHINA_REGIONS.put("云南省",   new String[]{"昆明","曲靖","玉溪","保山","昭通","丽江","普洱","临沧","楚雄","红河","文山","西双版纳","大理","德宏","怒江","迪庆"});
        CHINA_REGIONS.put("西藏自治区", new String[]{"拉萨","日喀则","昌都","林芝","山南","那曲","阿里"});
        CHINA_REGIONS.put("陕西省",   new String[]{"西安","铜川","宝鸡","咸阳","渭南","延安","汉中","榆林","安康","商洛"});
        CHINA_REGIONS.put("甘肃省",   new String[]{"兰州","嘉峪关","金昌","白银","天水","武威","张掖","平凉","酒泉","庆阳","定西","陇南","临夏","甘南"});
        CHINA_REGIONS.put("青海省",   new String[]{"西宁","海东","海北","黄南","海南","果洛","玉树","海西"});
        CHINA_REGIONS.put("宁夏回族自治区", new String[]{"银川","石嘴山","吴忠","固原","中卫"});
        CHINA_REGIONS.put("新疆维吾尔自治区", new String[]{"乌鲁木齐","克拉玛依","吐鲁番","哈密","昌吉","博尔塔拉","巴音郭楞","阿克苏","克孜勒苏","喀什","和田","伊犁","塔城","阿勒泰","石河子"});
        CHINA_REGIONS.put("香港特别行政区", new String[]{"中西区","湾仔区","东区","南区","油尖旺区","深水埗区","九龙城区","黄大仙区","观塘区","荃湾区","屯门区","元朗区","北区","大埔区","沙田区","西贡区","葵青区","离岛区"});
        CHINA_REGIONS.put("澳门特别行政区", new String[]{"花地玛堂区","圣安多尼堂区","大堂区","望德堂区","风顺堂区","嘉模堂区","圣方济各堂区","路氹填海区"});
        CHINA_REGIONS.put("台湾省",   new String[]{"台北","高雄","台中","台南","新北","桃园","基隆","新竹","嘉义","彰化","屏东","宜兰","花莲","台东","澎湖"});
    }

    @Override
    public void afterPropertiesSet() {
        System.out.println("[NEP] ========== DataInitializer 开始执行 ==========");
        try {
            // 初始化网格区域
            if (gridRegionMapper.countAll() == 0) {
                for (Map.Entry<String, String[]> entry : CHINA_REGIONS.entrySet()) {
                    String province = entry.getKey();
                    String[] cities = entry.getValue();
                    boolean first = true;
                    for (String city : cities) {
                        insertGrid(province, city, null, first);
                        first = false;
                    }
                }
                System.out.println("[NEP] 全国网格区域初始化完成: " + CHINA_REGIONS.size() + " 个省/区, "
                    + CHINA_REGIONS.values().stream().mapToInt(a -> a.length).sum() + " 个城市");
            }

            // 初始化管理员账号（仅首次创建，启动不重置密码）
            NepmUser admin = nepmUserMapper.selectByEmployeeCode("ADMIN001");
            if (admin == null) {
                admin = new NepmUser();
                admin.setEmployeeCode("ADMIN001");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRealName("张管理");
                admin.setStatus(1);
                admin.setCreateTime(LocalDateTime.now());
                nepmUserMapper.insert(admin);
                System.out.println("[NEP] 管理员账号创建: ADMIN001 / admin123");
            }

            // 初始化网格员账号（仅首次创建，启动不重置密码）
            for (String[] info : GRID_USER_INFO) {
                NepgUser gu = nepgUserMapper.selectByEmployeeCode(info[0]);
                if (gu == null) {
                    GridRegion gr = gridRegionMapper.selectByProvinceAndCity(info[3], info[4]);
                    gu = new NepgUser();
                    gu.setEmployeeCode(info[0]); gu.setRealName(info[1]); gu.setPhone(info[2]);
                    gu.setGridId(gr != null ? gr.getId() : 1); gu.setIsWorking(1);
                    gu.setPassword(passwordEncoder.encode("grid123"));
                    gu.setStatus(1);
                    gu.setCreateTime(LocalDateTime.now());
                    nepgUserMapper.insert(gu);
                    System.out.println("[NEP] 网格员创建: " + info[0] + " / grid123");
                }
            }

            // 种子数据
            long reportCount = reportMapper.countAll();
            if (reportCount == 0) {
                System.out.println("[NEP] 数据库为空，开始生成种子数据...");
                try {
                    initSampleData();
                    System.out.println("[NEP] 种子数据生成完毕 (" + reportMapper.countAll() + " 条报告)");
                } catch (Exception e) {
                    System.err.println("[NEP] 种子数据生成失败: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("[NEP] 数据库已有 " + reportCount + " 条报告，种子数据已存在，跳过生成");
            }
        } catch (Exception e) {
            System.err.println("[NEP] DataInitializer 执行异常: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("[NEP] ========== DataInitializer 执行完毕 ==========");
    }

    private void initSampleData() {
        System.out.println("[NEP] ===== 开始生成全国样例数据 =====");
        List<NepgUser> allGridUsers = new ArrayList<>();
        for (String[] info : GRID_USER_INFO) {
            NepgUser gu = nepgUserMapper.selectByEmployeeCode(info[0]);
            if (gu != null && gu.getIsWorking() == 1) allGridUsers.add(gu);
        }
        System.out.println("[NEP] 在岗网格员: " + allGridUsers.size() + " 人");

        NepsUser[] users = createSupervisors();
        System.out.println("[NEP] 监督员: " + users.length + " 人就绪");

        int reportsCreated = createNationalReports(users);
        System.out.println("[NEP] 监督报告总数: " + reportMapper.countAll() + " (新增 " + reportsCreated + ")");

        createAssignments(allGridUsers);
        System.out.println("[NEP] 任务指派总数: " + assignmentMapper.countAll());
        System.out.println("[NEP] AQI实测总数: " + measurementMapper.countAll());
        System.out.println("[NEP] ===== 样例数据生成完毕 =====");
    }

    private NepsUser[] createSupervisors() {
        String[][] info = {
            {"13900000001","张明","30","1","辽宁省沈阳市浑南区"},
            {"13900000002","李红","25","0","北京市朝阳区望京街道"},
            {"13900000003","王强","35","1","上海市浦东新区陆家嘴"},
            {"13900000004","赵芳","28","0","广东省广州市天河区"},
            {"13900000005","刘伟","32","1","河北省石家庄市长安区"},
            {"13900000006","陈静","27","0","湖北省武汉市洪山区"},
            {"13900000007","杨勇","40","1","四川省成都市武侯区"},
            {"13900000008","周婷","23","0","陕西省西安市雁塔区"},
            {"13900000009","吴刚","33","1","江苏省南京市鼓楼区"},
            {"13900000010","郑丽","29","0","河南省郑州市金水区"},
        };
        NepsUser[] users = new NepsUser[info.length];
        for (int i = 0; i < info.length; i++) {
            NepsUser u = nepsUserMapper.selectByPhone(info[i][0]);
            if (u == null) {
                u = new NepsUser();
                u.setPhone(info[i][0]); u.setPassword(passwordEncoder.encode("test123"));
                u.setRealName(info[i][1]); u.setAge(Integer.parseInt(info[i][2]));
                u.setGender(Integer.parseInt(info[i][3]));
                GridRegion gr = null;
                Set<String> allPvs = new HashSet<>();
                for (GridRegion g : gridRegionMapper.selectAll()) allPvs.add(g.getProvince());
                for (String dbPv : allPvs) {
                    if (info[i][4].contains(dbPv.replace("省","").replace("市","").replace("自治区","").replace("特别行政区",""))) {
                        gr = gridRegionMapper.selectOneByProvinceLimit1(dbPv);
                        break;
                    }
                }
                u.setGridId(gr != null ? gr.getId() : 1);
                u.setAddressDetail(info[i][4]); u.setStatus(1);
                nepsUserMapper.insert(u);
            }
            users[i] = u;
        }
        return users;
    }

    private int createNationalReports(NepsUser[] users) {
        String[] months = {"2026-01","2026-02","2026-03","2026-04","2026-05"};
        String[] addrSuffixes = {"中心城区","新城区","开发区","老城区","近郊区","高新区","工业园区","居住区"};
        String[] surroundings = {"无","工地扬尘","工厂排烟","汽车尾气","交通拥堵","餐饮油烟","露天焚烧","锅炉燃煤","化工排放","道路扬尘","秸秆焚烧","供暖燃煤"};

        List<GridRegion> allGrids = gridRegionMapper.selectAll();
        Map<String, List<GridRegion>> provinceGrids = new LinkedHashMap<>();
        for (GridRegion g : allGrids) {
            provinceGrids.computeIfAbsent(g.getProvince(), k -> new ArrayList<>()).add(g);
        }

        int inserted = 0, counter = 0;
        int citiesPerProvince = 8;

        for (Map.Entry<String, List<GridRegion>> entry : provinceGrids.entrySet()) {
            String province = entry.getKey();
            List<GridRegion> cities = entry.getValue();
            boolean isHeavy = province.contains("河北") || province.contains("山西") || province.contains("山东") || province.contains("河南");

            int nCities = Math.min(cities.size(), citiesPerProvince);
            int rpc = isHeavy ? 3 : 2;

            for (int ci = 0; ci < nCities; ci++) {
                GridRegion gr = cities.get(ci);
                for (int ri = 0; ri < rpc; ri++) {
                    int ui = counter % users.length;
                    String addr = province + gr.getCity() + addrSuffixes[(ci + ri) % addrSuffixes.length];

                    long exists = reportMapper.countByGridIdAndAddress(gr.getId(), addr);
                    if (exists > 0) continue;

                    int baseV = isHeavy ? 2 : 1;
                    int visual = Math.min(4, baseV + (counter % 3));
                    int smell  = Math.min(4, baseV + ((counter + 1) % 3));
                    int body   = Math.min(4, baseV + ((counter + 2) % 3));
                    int estimated = Math.max(Math.max(visual, smell), body);

                    int mod20 = counter % 20;
                    int status = mod20 < 12 ? 2 : mod20 < 17 ? 1 : 0;

                    String month = months[counter % months.length];
                    String day = String.format("%02d", 1 + ((counter * 7) % 28));
                    String hour = String.format("%02d", 6 + ((counter * 3) % 16));
                    String minute = String.format("%02d", (counter * 17) % 60);

                    SupervisionReport r = new SupervisionReport();
                    r.setUserId(users[ui].getId()); r.setGridId(gr.getId());
                    r.setAddressDetail(addr);
                    r.setVisualStatus(Math.max(1, visual)); r.setSmellStatus(Math.max(1, smell));
                    r.setBodyStatus(Math.max(1, body)); r.setEstimatedLevel(Math.max(1, estimated));
                    r.setSurrounding(surroundings[counter % surroundings.length]);
                    r.setStatus(status);
                    r.setDescription(month+"-"+day+" 空气质量"+(estimated<=2?"良好":"较差"));
                    r.setCreateTime(LocalDateTime.of(
                        Integer.parseInt(month.substring(0,4)), Integer.parseInt(month.substring(5,7)),
                        Integer.parseInt(day), Integer.parseInt(hour), Integer.parseInt(minute)));
                    reportMapper.insert(r);
                    inserted++;
                    counter++;
                }
            }
        }
        System.out.println("[NEP] 已覆盖 " + provinceGrids.size() + " 个省, 生成 " + inserted + " 条报告");
        return inserted;
    }

    private void createAssignments(List<NepgUser> allGridUsers) {
        List<SupervisionReport> allReports = reportMapper.selectAll();

        Map<Integer, NepgUser> gridUserByGrid = new HashMap<>();
        Map<String, List<NepgUser>> gridUserByProvince = new HashMap<>();
        for (NepgUser gu : allGridUsers) {
            gridUserByGrid.put(gu.getGridId(), gu);
            GridRegion ggr = gridRegionMapper.selectById(gu.getGridId());
            if (ggr != null) {
                gridUserByProvince.computeIfAbsent(ggr.getProvince(), k -> new ArrayList<>()).add(gu);
            }
        }

        int assigned = 0, measured = 0, localCount = 0, sameProvCount = 0;

        for (SupervisionReport r : allReports) {
            if (assignmentMapper.countByReportId(r.getId()) > 0) continue;

            GridRegion reportGrid = gridRegionMapper.selectById(r.getGridId());
            NepgUser assignee = null;
            int assignType;

            assignee = gridUserByGrid.get(r.getGridId());
            if (assignee != null) {
                assignType = 1;
                localCount++;
            } else if (reportGrid != null) {
                List<NepgUser> sameProv = gridUserByProvince.get(reportGrid.getProvince());
                if (sameProv != null && !sameProv.isEmpty()) {
                    assignee = sameProv.get(0);
                    assignType = 2;
                    sameProvCount++;
                } else {
                    continue;
                }
            } else {
                continue;
            }

            TaskAssignment ta = new TaskAssignment();
            ta.setReportId(r.getId()); ta.setGridUserId(assignee.getId());
            ta.setAssignType(assignType); ta.setAssignBy(1);
            assignmentMapper.insert(ta);
            assigned++;

            if (r.getStatus() == 0) { r.setStatus(1); reportMapper.updateById(r); }
            if (r.getStatus() == 2) {
                int offset = (r.getId() % 3) - 1;
                int lv = Math.min(5, Math.max(1, r.getEstimatedLevel() + offset));
                AqiMeasurement m = new AqiMeasurement();
                m.setAssignmentId(ta.getId()); m.setGridUserId(assignee.getId());
                m.setPm25Level(Math.min(5, Math.max(1, lv + ((r.getId() + 1) % 3 - 1))));
                m.setSo2Level(Math.min(5, Math.max(1, lv + ((r.getId() + 2) % 3 - 1))));
                m.setCoLevel(Math.min(5, Math.max(1, lv + (r.getId() % 2 == 0 ? 0 : -1))));
                m.setAqiLevel(lv);
                LocalDateTime mt = r.getCreateTime() != null
                    ? r.getCreateTime().plusDays(1 + (r.getId() % 5))
                    : LocalDateTime.now().minusDays(r.getId() % 180);
                m.setMeasureTime(mt); m.setCreateTime(mt);
                measurementMapper.insert(m);
                measured++;
            }
        }
        System.out.println("[NEP] 任务指派: " + assigned + " 条 (本地:" + localCount + " 同省:" + sameProvCount + "), 实测: " + measured + " 条");
    }

    private void insertGrid(String province, String city, String code, boolean capital) {
        GridRegion g = new GridRegion();
        g.setProvince(province); g.setCity(city);
        g.setCityCode(code); g.setIsCapital(capital ? 1 : 0);
        g.setIsActive(1);
        gridRegionMapper.insert(g);
    }
}
