package com.ak.volumeSequence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties 
@PropertySource("classpath:balodabazar.properties") 
public class BalodaBazarVolumeSequence {

	@Value("${2018}")
	private String seq2018;
	
	@Value("${2017}")
	private String seq2017;
	
	public String getSeq2018() {
		return seq2018;
	}

	public void setSeq2018(String seq2018) {
		this.seq2018 = seq2018;
	}

	public String getSeq2017() {
		return seq2017;
	}

	public void setSeq2017(String seq2017) {
		this.seq2017 = seq2017;
	}

	public String getSeq2016() {
		return seq2016;
	}

	public void setSeq2016(String seq2016) {
		this.seq2016 = seq2016;
	}

	@Value("${2016}")
	private String seq2016;

	

}
