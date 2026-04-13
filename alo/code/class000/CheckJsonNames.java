package class000;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckJsonNames {

    // --- 自定义哈希表节点 (链地址法) ---
    static class HashNode {
        String key;       // 原始字符串
        long hashValue;   // 自定义哈希值
        HashNode next;    // 下一个节点

        public HashNode(String key, long hashValue) {
            this.key = key;
            this.hashValue = hashValue;
            this.next = null;
        }
    }

    // --- 自定义哈希表实现 ---
    static class CustomHashTable {
        private final int capacity = 1024; 
        private final HashNode[] buckets;
        private final Map<String, Integer> statsMap; // 统计出现次数

        public CustomHashTable() {
            buckets = new HashNode[capacity];
            statsMap = new HashMap<>();
        }

        /**
         * 【核心要求】重写字符串哈希算法
         * 使用 DJB2 算法: hash = 5381; hash = hash * 33 + c;
         */
        public long computeHash(String str) {
            if (str == null) return 0;
            long hash = 5381;
            for (int i = 0; i < str.length(); i++) {
                char c = str.charAt(i);
                // (hash << 5) + hash 等价于 hash * 33
                hash = ((hash << 5) + hash) + c;
            }
            return hash;
        }

        /**
         * 添加元素并检查是否重复
         * @return true 如果已存在 (重复), false 如果是新元素
         */
        public boolean addAndCheck(String key) {
            long hashVal = computeHash(key);
            // 确保索引为正数（避免 Long.MIN_VALUE 取绝对值溢出问题）
            int index = (int) ((hashVal & Long.MAX_VALUE) % capacity);

            HashNode current = buckets[index];

            // 1. 遍历链表查找
            while (current != null) {
                // 必须同时满足：哈希值相同 AND 字符串内容完全相同
                // 这能防止哈希碰撞导致的误判
                if (current.hashValue == hashVal && current.key.equals(key)) {
                    statsMap.put(key, statsMap.getOrDefault(key, 0) + 1);
                    return true; // 发现重复
                }
                current = current.next;
            }

            // 2. 未找到，插入新节点到链表头部
            HashNode newNode = new HashNode(key, hashVal);
            newNode.next = buckets[index];
            buckets[index] = newNode;

            statsMap.putIfAbsent(key, 1);
            return false; // 无重复
        }

        public void printReport() {
            System.out.println("\n=== 🛡️ 重复检测报告 (基于自定义哈希) ===");
            boolean foundAny = false;
            
            for (Map.Entry<String, Integer> entry : statsMap.entrySet()) {
                if (entry.getValue() > 1) {
                    System.out.printf("❌ 重复发现: [%s]\n", entry.getKey());
                    System.out.printf("   - 出现次数: %d\n", entry.getValue());
                    System.out.printf("   - 自定义哈希值: %d\n", computeHash(entry.getKey()));
                    foundAny = true;
                }
            }

            if (!foundAny) {
                System.out.println("✅ 恭喜！所有 name 字段均唯一，无重复值。");
            }
            
            System.out.println("----------------------------------------");
            System.out.println("总提取数量: " + statsMap.values().stream().mapToInt(Integer::intValue).sum());
            System.out.println("唯一键数量: " + statsMap.size());
        }
    }

    public static void main(String[] args) {
        // 请确保文件名正确，如果是相对路径，需与 .class 文件同目录
        String filePath = "/Users/angdou/qac/algorithm-journey/src/class000/dialogVar.txt";
        CustomHashTable table = new CustomHashTable();

        // 针对 JSON 格式的正则: 匹配 "name": "具体内容"
        // 解释:
        // "name"      : 匹配字面量 "name"
        // \\s*:\\s*   : 匹配冒号及周围可能的空格
        // "([^"]+)"   : 捕获双引号内的非引号字符作为组1
        Pattern pattern = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineCount = 0;
            int matchCount = 0;

            System.out.println("🚀 开始解析 JSON 文件: " + filePath);

            while ((line = br.readLine()) != null) {
                lineCount++;
                Matcher matcher = pattern.matcher(line);

                while (matcher.find()) {
                    String nameValue = matcher.group(1);
                    matchCount++;
                    
                    boolean isDuplicate = table.addAndCheck(nameValue);
                    
                    if (isDuplicate) {
                        System.out.printf("⚠️ [行 %d] 检测到重复 Name: %s\n", lineCount, nameValue);
                    }
                }
            }

            System.out.println("📄 解析完成。共扫描 " + lineCount + " 行，提取 " + matchCount + " 个 name 字段。");
            table.printReport();

        } catch (IOException e) {
            System.err.println("❌ 文件读取错误: " + e.getMessage());
            System.out.println("提示: 请确认文件 '" + filePath + "' 存在于当前目录下。");
        }
    }
}