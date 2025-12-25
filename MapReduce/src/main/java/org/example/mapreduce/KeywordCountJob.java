package org.example.mapreduce;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.util.HashSet;
import java.util.Set;
import java.util.StringTokenizer;

public class KeywordCountJob {

    public static class KeywordMapper extends Mapper<Object, Text, Text, IntWritable> {

        private final static IntWritable one = new IntWritable(1);
        private Text word = new Text();
        private Set<String> keywordsToCount = new HashSet<>();

        @Override
        protected void setup(Context context) throws IOException, InterruptedException {
            // Try to get the keyword file from the Distributed Cache
            URI[] cacheFiles = context.getCacheFiles();
            if (cacheFiles != null && cacheFiles.length > 0) {
                // In local mode, the URI might be the absolute path
                // Handle Windows file URI format specifically
                String pathStr = cacheFiles[0].toString();
                
                // Remove "file:/" or "file://" prefix if present to get a valid Windows path
                if (pathStr.startsWith("file:/")) {
                    pathStr = pathStr.substring("file:/".length());
                }
                // If it starts with a slash like "/c:/...", remove the leading slash
                if (pathStr.startsWith("/") && pathStr.indexOf(':') == 2) {
                    pathStr = pathStr.substring(1);
                }
                
                // Decode URL encoded characters (like %20 for spaces)
                pathStr = java.net.URLDecoder.decode(pathStr, "UTF-8");

                Path path = new Path(pathStr);
                
                // On Windows local runner, we might need to read the file directly from the path
                // or the symlink. For simplicity in local standalone, we read the file.
                try (BufferedReader reader = new BufferedReader(new FileReader(pathStr))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.trim().isEmpty()) {
                            keywordsToCount.add(line.trim().toLowerCase());
                        }
                    }
                }
            }
        }

        @Override
        public void map(Object key, Text value, Context context) throws IOException, InterruptedException {
            // Tokenize the input line
            StringTokenizer itr = new StringTokenizer(value.toString());
            while (itr.hasMoreTokens()) {
                String token = itr.nextToken();
                // Clean the token: remove punctuation, convert to lowercase
                String cleanToken = token.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
                
                if (keywordsToCount.contains(cleanToken)) {
                    word.set(cleanToken);
                    context.write(word, one);
                }
            }
        }
    }

    public static class IntSumReducer extends Reducer<Text, IntWritable, Text, IntWritable> {
        private IntWritable result = new IntWritable();

        @Override
        public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
            int sum = 0;
            for (IntWritable val : values) {
                sum += val.get();
            }
            result.set(sum);
            context.write(key, result);
        }
    }

    public static void main(String[] args) throws Exception {
        // Set HADOOP_HOME to a dummy value to bypass the check on Windows if winutils is not present
        // This is a workaround for local testing without a full Hadoop installation on Windows
        if (System.getProperty("hadoop.home.dir") == null) {
            System.setProperty("hadoop.home.dir", "c:\\winutils");
        }
        
        // Workaround for "UnsatisfiedLinkError: org.apache.hadoop.io.nativeio.NativeIO$Windows.access0"
        // This error happens because the native Hadoop library (hadoop.dll) is either missing, 
        // incompatible, or Java is unable to call the native method 'access0'.
        // We can bypass this by forcing the code to think it's not running on Windows or by mocking the check.
        // However, a cleaner way in code without external dlls is difficult.
        // But since we are already here, let's try to ensure the library path includes our bin.
        String path = System.getProperty("java.library.path");
        if (!path.contains("c:\\winutils\\bin")) {
             System.setProperty("java.library.path", path + ";c:\\winutils\\bin");
        }
        
        Configuration conf = new Configuration();
        
        // Enable parallel execution for LocalJobRunner
        // This allows multiple mappers to run simultaneously in separate threads
        conf.set("mapreduce.job.local.dir", "c:\\tmp\\hadoop-local-dir");
        conf.setInt("mapreduce.local.map.tasks.maximum", 3); // Allow up to 3 concurrent maps
        conf.setInt("mapreduce.local.reduce.tasks.maximum", 2); // Allow up to 2 concurrent reduces
        
        // Set up paths
        // Assuming running from project root or similar. Adjust paths as necessary.
        // Using absolute paths based on workspace info for reliability in this environment.
        String basePath = "c:\\Users\\25565\\Desktop\\my_backend_1\\MapReduce\\";
        String inputPath = basePath + "description";
        String outputPath = basePath + "output";
        String keywordPath = basePath + "description\\keyword";

        // Clean up output directory if it exists
        FileSystem fs = FileSystem.get(conf);
        Path outputDir = new Path(outputPath);
        if (fs.exists(outputDir)) {
            fs.delete(outputDir, true);
        }

        Job job = Job.getInstance(conf, "keyword count");
        job.setJarByClass(KeywordCountJob.class);
        job.setMapperClass(KeywordMapper.class);
        job.setCombinerClass(IntSumReducer.class);
        job.setReducerClass(IntSumReducer.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);

        // Add keyword file to Distributed Cache
        job.addCacheFile(new URI("file:///" + keywordPath.replace("\\", "/")));

        // Set input to read only .txt files to avoid reading the 'keyword' file itself as content
        // Note: FileInputFormat.addInputPath accepts a directory. 
        // To filter, we would typically use a PathFilter, but simply pointing to the directory 
        // will include 'keyword' file if it's in the same folder.
        // Let's try to add specific files or use a glob if supported.
        // Hadoop supports glob patterns in input paths.
        FileInputFormat.addInputPath(job, new Path("file:///" + inputPath.replace("\\", "/") + "/*.txt"));
        
        FileOutputFormat.setOutputPath(job, new Path("file:///" + outputPath.replace("\\", "/")));

        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
