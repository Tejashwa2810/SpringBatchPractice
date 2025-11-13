package com.example.SpringBatchPractice.config;

import com.example.SpringBatchPractice.entity.Customers;
import com.example.SpringBatchPractice.repository.CustomerRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SpringBatchConfig {

    @Autowired
    private CustomerRepository customerRepository;

    @Bean
    public FlatFileItemReader<Customers> reader(){
        return new FlatFileItemReaderBuilder<Customers>()
                .name("customerItemReader")
                .resource(new ClassPathResource("customers-100.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper())
                .targetType(Customers.class)
                .build();
    }

    // Marks this method as a Spring Bean — meaning Spring will manage and inject it wherever needed
    @Bean
    public LineMapper<Customers> lineMapper() {

        // Create a new DefaultLineMapper instance that will map lines from a file to Customer objects
        DefaultLineMapper<Customers> lineMapper = new DefaultLineMapper<>();

        // Create a tokenizer that splits each line of input based on a specific delimiter (e.g., comma)
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();

        // Set the delimiter to a comma (since we are parsing a CSV file)
        lineTokenizer.setDelimiter(",");

        // Set to false so that the tokenizer does not fail if the number of tokens per line is inconsistent
        lineTokenizer.setStrict(false);

        // Define the names of the columns in the CSV file
        // Each name here corresponds to a property in the Customers class (or will be mapped to one)
        lineTokenizer.setNames("index", "customerId", "firstName", "lastName", "company",
                "city", "country", "phone1", "phone2", "email",
                "subscriptionDate", "website");

        // Create a field set mapper that maps the tokenized line data to a Customers object
        BeanWrapperFieldSetMapper<Customers> fieldSetMapper = new BeanWrapperFieldSetMapper<>();

        // Tell the field set mapper that it should map data into the Customers class
        fieldSetMapper.setTargetType(Customers.class);

        // Associate the tokenizer (which splits lines) with the line mapper
        lineMapper.setLineTokenizer(lineTokenizer);

        // Associate the field set mapper (which converts tokenized fields into a Customer object)
        // with the line mapper so that each line gets converted properly
        lineMapper.setFieldSetMapper(fieldSetMapper);

        // Finally, return the fully configured line mapper
        // Spring Batch will use this bean to read and map each line of the input CSV file
        return lineMapper;
    }

    @Bean
    CustomerProcessor processor(){
        return new CustomerProcessor();
    }

    @Bean
    RepositoryItemWriter<Customers> writer(){
        RepositoryItemWriter<Customers> writer = new RepositoryItemWriter<>();
        writer.setRepository(customerRepository);
        writer.setMethodName("save");
        return writer;
    }

    @Bean
    public Job job(JobRepository jobRepository, Step step){
        return new JobBuilder("importPersons", jobRepository)
                .start(step)
                .build();
    }

    @Bean
    public Step step(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("csv-import-step", jobRepository)
                .<Customers, Customers>chunk(1000, transactionManager)
                .reader(reader())
                .processor(processor())
                .writer(writer())
                .build();
    }

}
