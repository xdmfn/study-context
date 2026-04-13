package class000;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckDuplicateNames {

    // 自定义哈希表节点
    static class HashNode {
        String key;       // 存储原始的 name 字符串，用于二次确认（防止哈希碰撞误判）
        long hashValue;   // 存储自定义计算的哈希值
        HashNode next;    // 链表.next，用于处理哈希冲突（链地址法）

        public HashNode(String key, long hashValue) {
            this.key = key;
            this.hashValue = hashValue;
            this.next = null;
        }
    }

    // 自定义简易哈希表结构
    static class CustomHashTable {
        private final int capacity = 1024; // 桶的大小
        private final HashNode[] buckets;
        private final Map<String, Integer> occurrenceMap; // 用于记录重复次数和具体位置

        public CustomHashTable() {
            buckets = new HashNode[capacity];
            occurrenceMap = new HashMap<>();
        }

        /**
         * 核心：重写字符串哈希算法 (使用 DJB2 算法)
         * 公式: hash = 5381
         *       hash = ((hash << 5) + hash) + c  (即 hash * 33 + c)
         */
        public long computeHash(String str) {
            if (str == null) return 0;
            long hash = 5381;
            for (int i = 0; i < str.length(); i++) {
                char c = str.charAt(i);
                // hash * 33 + c
                hash = ((hash << 5) + hash) + c; 
            }
            return hash;
        }

        /**
         * 添加并检查重复
         * @return 如果该值之前已经存在，返回 true (表示发现重复)，否则返回 false
         */
        public boolean addAndCheck(String key) {
            long hashVal = computeHash(key);
            int index = (int) (Math.abs(hashVal) % capacity);

            HashNode current = buckets[index];

            // 遍历链表检查是否真的存在相同的 key
            while (current != null) {
                // 1. 先比哈希值 (快速筛选)
                // 2. 再比字符串内容 (防止哈希碰撞)
                if (current.hashValue == hashVal && current.key.equals(key)) {
                    // 发现重复
                    occurrenceMap.put(key, occurrenceMap.getOrDefault(key, 0) + 1);
                    return true;
                }
                current = current.next;
            }

            // 如果没有找到，则插入新节点到链表头部
            HashNode newNode = new HashNode(key, hashVal);
            newNode.next = buckets[index];
            buckets[index] = newNode;
            
            // 首次出现记为 1
            occurrenceMap.putIfAbsent(key, 1);
            return false;
        }

        public void printDuplicates() {
            System.out.println("\n=== 重复检测结果 ===");
            boolean hasDuplicates = false;
            for (Map.Entry<String, Integer> entry : occurrenceMap.entrySet()) {
                if (entry.getValue() > 1) {
                    System.out.printf("发现重复 Name: [%s] (共出现 %d 次, 自定义哈希值: %d)\n", 
                            entry.getKey(), entry.getValue(), computeHash(entry.getKey()));
                    hasDuplicates = true;
                }
            }
            if (!hasDuplicates) {
                System.out.println("✅ 未检测到任何重复的 name 字段。");
            }
        }
        
        public int getTotalUnique() {
            return occurrenceMap.size();
        }
    }

    public static void main(String[] args) {
        String filePath = "dialogVar.txt"; // 确保文件在当前目录下，或填写绝对路径
        CustomHashTable hashTable = new CustomHashTable();

        // 正则表达式匹配 "name": "value"
        // 兼容空格变化，例如 "name" : "value"
        Pattern pattern = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            int totalFound = 0;

            System.out.println("开始扫描文件: " + filePath);
            
            while ((line = br.readLine()) != null) {
                lineNum++;
                Matcher matcher = pattern.matcher(line);
                
                while (matcher.find()) {
                    String nameValue = matcher.group(1);
                    totalFound++;
                    
                    boolean isDuplicate = hashTable.addAndCheck(nameValue);
                    
                    if (isDuplicate) {
                        System.out.printf("[行 %d] 发现重复项: %s\n", lineNum, nameValue);
                    }
                }
            }

            System.out.println("\n扫描完成。");
            System.out.println("总共提取到 name 字段数量: " + totalFound);
            System.out.println("去重后唯一 name 数量: " + hashTable.getTotalUnique());
            
            // 打印详细重复报告
            hashTable.printDuplicates();

        } catch (IOException e) {
            System.err.println("文件读取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}